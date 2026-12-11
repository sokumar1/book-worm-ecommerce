package com.bookworm.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.bookworm.dto.PaymentRequest;
import com.bookworm.entity.PaymentMethod;
import com.bookworm.service.payment.GatewayResult;
import com.bookworm.service.payment.MockPaymentGateway;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MockPaymentGatewayTest {

    private final MockPaymentGateway gateway = new MockPaymentGateway();
    private final BigDecimal amount = new BigDecimal("42.00");

    @Test
    void approvesCardsUpiAndWallets() {
        assertThat(gateway.charge(amount, new PaymentRequest(PaymentMethod.CREDIT_CARD, "4111111111111111", "A B", null, null)))
                .isInstanceOf(GatewayResult.Approved.class);
        assertThat(gateway.charge(amount, new PaymentRequest(PaymentMethod.DEBIT_CARD, "5500005555555559", "A B", null, null)))
                .isInstanceOf(GatewayResult.Approved.class);
        assertThat(gateway.charge(amount, new PaymentRequest(PaymentMethod.UPI, null, null, "reader@bank", null)))
                .isInstanceOf(GatewayResult.Approved.class);
        assertThat(gateway.charge(amount, new PaymentRequest(PaymentMethod.WALLET, null, null, null, "W-1")))
                .isInstanceOf(GatewayResult.Approved.class);
    }

    @Test
    void declinesDocumentedFailureInstruments() {
        assertThat(gateway.charge(amount, new PaymentRequest(PaymentMethod.CREDIT_CARD, "4000000000000000", "A B", null, null)))
                .isInstanceOf(GatewayResult.Declined.class);
        assertThat(gateway.charge(amount, new PaymentRequest(PaymentMethod.UPI, null, null, "fail@bank", null)))
                .isInstanceOf(GatewayResult.Declined.class);
        assertThat(gateway.charge(amount, new PaymentRequest(PaymentMethod.WALLET, null, null, null, "EMPTY")))
                .isInstanceOf(GatewayResult.Declined.class);
    }
}
