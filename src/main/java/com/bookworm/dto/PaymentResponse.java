package com.bookworm.dto;

import com.bookworm.entity.PaymentMethod;
import com.bookworm.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long orderId,
        PaymentMethod method,
        PaymentStatus status,
        BigDecimal amount,
        String transactionRef,
        String failureReason,
        Instant createdAt) {
}
