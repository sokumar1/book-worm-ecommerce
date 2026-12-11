package com.bookworm.exception;

import lombok.Getter;

/** Thrown after the FAILED payment attempt has been persisted (transaction must not roll back). */
@Getter
public class PaymentDeclinedException extends BusinessException {

    private final Long paymentId;

    public PaymentDeclinedException(Long paymentId, String reason) {
        super(ErrorCode.PAYMENT_DECLINED, "Payment declined: " + reason);
        this.paymentId = paymentId;
    }
}
