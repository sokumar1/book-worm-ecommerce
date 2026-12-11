package com.bookworm.service.payment;

/** Outcome of a gateway charge. Sealed so callers must handle both cases (pattern-matching switch). */
public sealed interface GatewayResult {

    record Approved(String transactionRef) implements GatewayResult {
    }

    record Declined(String reason) implements GatewayResult {
    }
}
