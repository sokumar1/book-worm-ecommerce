package com.bookworm.service;

import com.bookworm.dto.CartResponse;
import com.bookworm.dto.CheckoutRequest;
import com.bookworm.dto.OrderResponse;
import com.bookworm.dto.PageResponse;
import com.bookworm.entity.OrderStatus;

public interface OrderService {

    /** Converts the active cart into a PENDING order (coupon, points, tax, stock reservation). */
    OrderResponse placeOrder(Long userId, CheckoutRequest request);

    PageResponse<OrderResponse> listOrders(Long userId, OrderStatus status, int page, int size);

    OrderResponse getOrder(Long userId, Long orderId);

    /** 48-hour cancellation policy; restocks, refunds and reverses gift points. */
    OrderResponse cancelOrder(Long userId, Long orderId);

    /** "Buy In Again": copies the items of a previous order into the active cart. */
    CartResponse buyAgain(Long userId, Long orderId);
}
