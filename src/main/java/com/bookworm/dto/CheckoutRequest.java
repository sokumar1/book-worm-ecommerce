package com.bookworm.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @NotNull @Valid Address shippingAddress,
        @Size(max = 40) String couponCode,
        @PositiveOrZero Integer pointsToRedeem) {
}
