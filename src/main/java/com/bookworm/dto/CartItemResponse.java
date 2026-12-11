package com.bookworm.dto;

import java.math.BigDecimal;

public record CartItemResponse(
        Long id,
        BookSummaryResponse book,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal) {
}
