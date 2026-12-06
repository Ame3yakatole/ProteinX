package com.proteinx.dto;

import com.proteinx.model.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public final class OrderDtos {
    public record OrderItemRequest(
            @NotBlank String productId,
            @Min(1) @Max(50) int quantity
    ) {}

    public record CreateOrderRequest(
            @NotBlank @Size(min = 2, max = 100) String customerName,
            @NotBlank @Email String customerEmail,
            @NotBlank @Size(min = 4, max = 250) String shippingAddress,
            boolean streakDiscountApplied,
            PaymentMethod paymentMethod,
            String upiId,
            @NotEmpty @Valid List<OrderItemRequest> items
    ) {}
}
