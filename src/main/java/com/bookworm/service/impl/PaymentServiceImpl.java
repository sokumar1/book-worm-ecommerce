package com.bookworm.service.impl;

import com.bookworm.dto.PaymentRequest;
import com.bookworm.dto.PaymentResponse;
import com.bookworm.entity.Order;
import com.bookworm.entity.OrderStatus;
import com.bookworm.entity.Payment;
import com.bookworm.entity.PaymentStatus;
import com.bookworm.entity.User;
import com.bookworm.exception.BusinessException;
import com.bookworm.exception.ErrorCode;
import com.bookworm.exception.PaymentDeclinedException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.mapper.PaymentMapper;
import com.bookworm.repository.OrderRepository;
import com.bookworm.repository.PaymentRepository;
import com.bookworm.service.PaymentService;
import com.bookworm.service.payment.GatewayResult;
import com.bookworm.service.payment.PaymentGateway;
import com.bookworm.service.support.PricingCalculator;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private static final Pattern UPI_ID = Pattern.compile("^[A-Za-z0-9._-]{2,64}@[A-Za-z0-9]{2,32}$");

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGateway gateway;
    private final PaymentMapper paymentMapper;
    private final PricingCalculator pricingCalculator;

    /** noRollbackFor: the FAILED attempt must be committed even though we signal the decline with an exception. */
    @Override
    @Transactional(noRollbackFor = PaymentDeclinedException.class)
    public PaymentResponse payOrder(Long userId, Long orderId, PaymentRequest request) {
        // Row lock: serialises concurrent payments / cancellation of the same order.
        Order order = orderRepository.findForUpdate(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException(ErrorCode.ORDER_NOT_PAYABLE,
                    "Only PENDING orders can be paid; this order is " + order.getStatus() + ".");
        }
        validateDetails(request);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(request.method());
        payment.setAmount(order.getTotal());

        switch (gateway.charge(order.getTotal(), request)) {
            case GatewayResult.Approved approved -> {
                payment.setStatus(PaymentStatus.SUCCESS);
                payment.setTransactionRef(approved.transactionRef());
                payment = paymentRepository.saveAndFlush(payment);

                int earned = pricingCalculator.pointsEarned(order.getTotal());
                order.setStatus(OrderStatus.CONFIRMED);
                order.setPointsEarned(earned);
                User user = order.getUser();
                user.setGiftPoints(user.getGiftPoints() + earned);
                return paymentMapper.toResponse(payment);
            }
            case GatewayResult.Declined declined -> {
                payment.setStatus(PaymentStatus.FAILED);
                payment.setFailureReason(declined.reason());
                payment = paymentRepository.saveAndFlush(payment);
                throw new PaymentDeclinedException(payment.getId(), declined.reason());
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> listPayments(Long userId, Long orderId) {
        orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return paymentMapper.toResponses(paymentRepository.findByOrderIdOrderByCreatedAtDescIdDesc(orderId));
    }

    @Override
    public void refundSuccessfulPayments(Order order) {
        for (Payment original : paymentRepository.findByOrderIdAndStatus(order.getId(), PaymentStatus.SUCCESS)) {
            Payment refund = new Payment();
            refund.setOrder(order);
            refund.setMethod(original.getMethod());
            refund.setAmount(original.getAmount());
            refund.setStatus(PaymentStatus.REFUNDED);
            refund.setTransactionRef("RFD-" + UUID.randomUUID().toString().replace("-", "")
                    .substring(0, 16).toUpperCase());
            paymentRepository.save(refund);
        }
    }

    private static void validateDetails(PaymentRequest request) {
        String problem = switch (request.method()) {
            case CREDIT_CARD, DEBIT_CARD -> isBlank(request.cardNumber()) || isBlank(request.cardHolderName())
                    ? "cardNumber and cardHolderName are required for card payments" : null;
            case UPI -> isBlank(request.upiId()) || !UPI_ID.matcher(request.upiId()).matches()
                    ? "a valid upiId (e.g. reader@bank) is required for UPI payments" : null;
            case WALLET -> isBlank(request.walletId())
                    ? "walletId is required for wallet payments" : null;
        };
        if (problem != null) {
            throw new BusinessException(ErrorCode.PAYMENT_DETAILS_INVALID, problem);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
