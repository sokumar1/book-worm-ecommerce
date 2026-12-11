package com.bookworm.service.payment;

import com.bookworm.dto.PaymentRequest;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Deterministic stand-in for a real PSP. Declines: card numbers ending in {@code 0000}, UPI ids starting with
 * {@code fail@}, and the wallet id {@code EMPTY}. Never logs or stores instrument details.
 */
@Slf4j
@Component
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public GatewayResult charge(BigDecimal amount, PaymentRequest request) {
        GatewayResult result = switch (request.method()) {
            case CREDIT_CARD, DEBIT_CARD -> request.cardNumber().endsWith("0000")
                    ? new GatewayResult.Declined("Card was declined by the issuer")
                    : approve();
            case UPI -> request.upiId().toLowerCase(Locale.ROOT).startsWith("fail@")
                    ? new GatewayResult.Declined("UPI transaction was rejected by the bank")
                    : approve();
            case WALLET -> "EMPTY".equalsIgnoreCase(request.walletId())
                    ? new GatewayResult.Declined("Insufficient wallet balance")
                    : approve();
        };
        log.info("Mock gateway {} {} for amount {}", request.method(),
                result instanceof GatewayResult.Approved ? "approved" : "declined", amount);
        return result;
    }

    private static GatewayResult approve() {
        return new GatewayResult.Approved("TXN-" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 16).toUpperCase(Locale.ROOT));
    }
}
