package com.proteinx.controller;

import com.proteinx.dto.AuthDtos.*;
import com.proteinx.model.Role;
import com.proteinx.model.User;
import com.proteinx.repository.UserRepository;
import com.proteinx.security.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String envAdminPasscode;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${proteinx.security.admin-passcode:}") String envAdminPasscode
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.envAdminPasscode = envAdminPasscode != null ? envAdminPasscode.trim() : "";
    }

    @GetMapping("/admin-status")
    public AdminStatusResponse adminStatus() {
        boolean envSet = !envAdminPasscode.isEmpty();
        boolean claimed = userRepository.existsByRole(Role.ADMIN);
        return new AdminStatusResponse(!envSet && !claimed, envSet);
    }

    @PostMapping("/admin-setup")
    public ResponseEntity<?> adminSetup(@Valid @RequestBody RegisterRequest request) {
        if (!envAdminPasscode.isEmpty() || userRepository.existsByRole(Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Admin access is already configured."));
        }

        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "An account with that email already exists."));
        }

        User admin = new User();
        admin.setName(request.name().trim());
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        String token = jwtService.generateToken(admin.getId(), admin.getEmail(), admin.getName(), Role.ADMIN);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, new UserResponse(admin.getId(), admin.getName(), admin.getEmail(), "ADMIN")));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "An account with this email already exists."));
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.CLIENT);
        userRepository.save(user);

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getName(), Role.CLIENT);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, new UserResponse(user.getId(), user.getName(), user.getEmail(), "CLIENT")));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        if (!envAdminPasscode.isEmpty() && normalizedEmail.equals("admin@proteinx.in")) {
            boolean matches = MessageDigest.isEqual(
                    request.password().getBytes(StandardCharsets.UTF_8),
                    envAdminPasscode.getBytes(StandardCharsets.UTF_8)
            );
            if (matches) {
                String token = jwtService.generateToken("env-admin", normalizedEmail, "Protein X Admin", Role.ADMIN);
                return ResponseEntity.ok(
                        new AuthResponse(token, new UserResponse("env-admin", "Protein X Admin", normalizedEmail, "ADMIN"))
                );
            }
        }

        var userOpt = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.password(), userOpt.get().getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password."));
        }

        User user = userOpt.get();
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getName(), user.getRole());
        return ResponseEntity.ok(
                new AuthResponse(token, new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name()))
        );
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal Claims claims) {
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Authentication required."));
        }
        return ResponseEntity.ok(Map.of(
                "user",
                new UserResponse(
                        claims.getSubject(),
                        claims.get("name", String.class),
                        claims.get("email", String.class),
                        claims.get("role", String.class)
                )
        ));
    }
}
