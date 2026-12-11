package com.bookworm.dto;

import com.bookworm.entity.OrderStatus;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        OrderStatus status,
        List<OrderItemResponse> items,
        PricingResponse pricing,
        Address shippingAddress,
        int pointsEarned,
        Instant createdAt,
        Instant cancellableUntil,
        Instant cancelledAt) {
}
