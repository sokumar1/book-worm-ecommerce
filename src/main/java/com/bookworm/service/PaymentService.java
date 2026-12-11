package com.bookworm.service;

import com.bookworm.dto.PaymentRequest;
import com.bookworm.dto.PaymentResponse;
import com.bookworm.entity.Order;
import java.util.List;

public interface PaymentService {

    /**
     * Charges a PENDING order through the gateway. Success confirms the order and awards gift points; a decline
     * is logged as a FAILED payment and raised as {@code PaymentDeclinedException} (the log row is committed).
     */
    PaymentResponse payOrder(Long userId, Long orderId, PaymentRequest request);

    List<PaymentResponse> listPayments(Long userId, Long orderId);

    /** Appends a REFUNDED record for every successful payment of the order (used on cancellation). */
    void refundSuccessfulPayments(Order order);
}
