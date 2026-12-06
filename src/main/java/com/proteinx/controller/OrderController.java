package com.proteinx.controller;

import com.proteinx.dto.OrderDtos.CreateOrderRequest;
import com.proteinx.dto.OrderDtos.OrderItemRequest;
import com.proteinx.model.*;
import com.proteinx.repository.OrderRepository;
import com.proteinx.repository.ProductRepository;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private static final Pattern UPI_PATTERN = Pattern.compile("^[a-z0-9._-]{2,64}@[a-z0-9.-]{2,32}$");
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final SecureRandom random = new SecureRandom();

    public OrderController(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal Claims claims
    ) {
        PaymentMethod method = request.paymentMethod() != null ? request.paymentMethod() : PaymentMethod.GPAY_UPI;
        String cleanUpi = request.upiId() != null ? request.upiId().trim().toLowerCase() : "";

        if (method == PaymentMethod.GPAY_UPI && !UPI_PATTERN.matcher(cleanUpi).matches()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Enter a valid GPay / UPI ID (e.g. name@okicici)."));
        }

        List<OrderItem> verifiedItems = new ArrayList<>();
        int subtotal = 0;

        for (OrderItemRequest itemReq : request.items()) {
            Product product = productRepository.findById(itemReq.productId()).orElse(null);
            if (product == null || !product.isActive()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid product: " + itemReq.productId()));
            }
            if (product.getStock() < itemReq.quantity()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Insufficient stock for " + product.getTitle()));
            }
            product.setStock(product.getStock() - itemReq.quantity());
            productRepository.save(product);

            verifiedItems.add(new OrderItem(product.getId(), product.getTitle(), product.getPrice(), itemReq.quantity()));
            subtotal += product.getPrice() * itemReq.quantity();
        }

        int discount = request.streakDiscountApplied() ? (int) Math.round(subtotal * 0.1) : 0;
        int total = Math.max(0, subtotal - discount);

        Order order = new Order();
        order.setOrderNumber("PX-" + (1000 + random.nextInt(9000)));
        order.setUserId(claims != null ? claims.getSubject() : null);
        order.setCustomerName(request.customerName().trim());
        order.setCustomerEmail(request.customerEmail().trim().toLowerCase());
        order.setShippingAddress(request.shippingAddress().trim());
        order.setItems(verifiedItems);
        order.setSubtotal(subtotal);
        order.setDiscountAmount(discount);
        order.setTotal(total);
        order.setPaymentMethod(method);
        order.setPaymentStatus(method == PaymentMethod.GPAY_UPI ? PaymentStatus.PAID_UPI : PaymentStatus.PENDING_COD);
        if (method == PaymentMethod.GPAY_UPI) {
            order.setUpiId(cleanUpi);
            order.setPaymentReference("GPAY-" + (100000 + random.nextInt(900000)));
        }

        orderRepository.save(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("order", order));
    }

    @GetMapping("/mine")
    public ResponseEntity<?> myOrders(@AuthenticationPrincipal Claims claims) {
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Authentication required."));
        }
        String userId = claims.getSubject();
        String email = claims.get("email", String.class);
        return ResponseEntity.ok(Map.of(
                "orders",
                orderRepository.findByUserIdOrCustomerEmailIgnoreCaseOrderByCreatedAtDesc(userId, email)
        ));
    }
}
