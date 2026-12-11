package com.bookworm.dto;

import com.bookworm.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Method-specific fields are cross-validated in PaymentService (PAYMENT_DETAILS_INVALID). */
public record PaymentRequest(
        @NotNull PaymentMethod method,
        @Pattern(regexp = "^\\d{12,19}$", message = "must be 12-19 digits") String cardNumber,
        @Size(max = 100) String cardHolderName,
        @Size(max = 100) String upiId,
        @Size(max = 64) String walletId) {
}
