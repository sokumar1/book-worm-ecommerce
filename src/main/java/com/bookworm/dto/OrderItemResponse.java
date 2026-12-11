package com.bookworm.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long bookId,
        String title,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal) {
}
