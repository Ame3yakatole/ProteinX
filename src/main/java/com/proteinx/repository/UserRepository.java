package com.proteinx.repository;

import com.proteinx.model.Role;
import com.proteinx.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByRole(Role role);
    List<User> findAllByRoleOrderByCreatedAtDesc(Role role);
}
