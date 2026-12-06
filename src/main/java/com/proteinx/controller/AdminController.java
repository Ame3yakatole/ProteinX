package com.proteinx.controller;

import com.proteinx.dto.AdminDtos.*;
import com.proteinx.model.Order;
import com.proteinx.model.Product;
import com.proteinx.model.Role;
import com.proteinx.repository.OrderRepository;
import com.proteinx.repository.ProductRepository;
import com.proteinx.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public AdminController(
            ProductRepository productRepository,
            OrderRepository orderRepository,
            UserRepository userRepository
    ) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/overview")
    public OverviewResponse overview() {
        List<Product> products = productRepository.findAll();
        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();
        List<ClientSummary> clients = userRepository.findAllByRoleOrderByCreatedAtDesc(Role.CLIENT)
                .stream()
                .map(u -> new ClientSummary(u.getId(), u.getName(), u.getEmail(), u.getRole().name(), u.getCreatedAt()))
                .toList();

        int totalRevenue = orders.stream().mapToInt(Order::getTotal).sum();
        int lowStockCount = (int) products.stream().filter(p -> p.getStock() < 20).count();

        return new OverviewResponse(
                new OverviewStats(totalRevenue, orders.size(), clients.size(), lowStockCount),
                products,
                orders,
                clients
        );
    }

    @PatchMapping("/products/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody UpdateProductRequest request
    ) {
        var productOpt = productRepository.findById(id);
        if (productOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Product product = productOpt.get();
        if (request.price() != null) {
            product.setPrice(request.price());
        }
        if (request.stock() != null) {
            product.setStock(request.stock());
        }
        if (request.active() != null) {
            product.setActive(request.active());
        }
        productRepository.save(product);
        return ResponseEntity.ok(Map.of("product", product));
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        var orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Order order = orderOpt.get();
        order.setStatus(request.status());
        orderRepository.save(order);
        return ResponseEntity.ok(Map.of("order", order));
    }
}
