package com.proteinx.dto;

import com.proteinx.model.Order;
import com.proteinx.model.OrderStatus;
import com.proteinx.model.Product;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;

public final class AdminDtos {
    public record UpdateProductRequest(
            @Min(1) @Max(100000) Integer price,
            @Min(0) @Max(10000) Integer stock,
            Boolean active
    ) {}

    public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {}

    public record ClientSummary(String id, String name, String email, String role, Instant createdAt) {}

    public record OverviewStats(int totalRevenue, int orderCount, int clientCount, int lowStockCount) {}

    public record OverviewResponse(
            OverviewStats stats,
            List<Product> products,
            List<Order> orders,
            List<ClientSummary> clients
    ) {}
}
