package com.bookworm.service.payment;

import com.bookworm.dto.PaymentRequest;
import java.math.BigDecimal;

public interface PaymentGateway {

    GatewayResult charge(BigDecimal amount, PaymentRequest request);
}
