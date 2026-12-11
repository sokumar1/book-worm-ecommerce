package com.bookworm.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(
        @NotNull Long bookId,
        @NotNull @Min(1) @Max(10) Integer quantity) {
}
