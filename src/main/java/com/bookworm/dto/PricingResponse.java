package com.bookworm.dto;

import java.math.BigDecimal;

public record PricingResponse(
        BigDecimal subtotal,
        String couponCode,
        BigDecimal couponDiscount,
        int pointsRedeemed,
        BigDecimal pointsDiscount,
        BigDecimal taxAmount,
        BigDecimal total) {
}
