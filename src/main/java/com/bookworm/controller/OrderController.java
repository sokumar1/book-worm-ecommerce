package com.bookworm.controller;

import com.bookworm.config.AuthenticatedUser;
import com.bookworm.dto.CartResponse;
import com.bookworm.dto.CheckoutRequest;
import com.bookworm.dto.OrderResponse;
import com.bookworm.dto.PageResponse;
import com.bookworm.entity.OrderStatus;
import com.bookworm.service.OrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Orders")
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@AuthenticationPrincipal AuthenticatedUser principal,
                                                    @Valid @RequestBody CheckoutRequest request) {
        OrderResponse order = orderService.placeOrder(principal.id(), request);
        return ResponseEntity.created(URI.create("/api/v1/orders/" + order.id())).body(order);
    }

    @GetMapping
    public PageResponse<OrderResponse> listOrders(@AuthenticationPrincipal AuthenticatedUser principal,
                                                  @RequestParam(required = false) OrderStatus status,
                                                  @RequestParam(defaultValue = "0") @Min(0) int page,
                                                  @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return orderService.listOrders(principal.id(), status, page, size);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@AuthenticationPrincipal AuthenticatedUser principal,
                                  @PathVariable Long orderId) {
        return orderService.getOrder(principal.id(), orderId);
    }

    @PostMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(@AuthenticationPrincipal AuthenticatedUser principal,
                                     @PathVariable Long orderId) {
        return orderService.cancelOrder(principal.id(), orderId);
    }

    @PostMapping("/{orderId}/buy-again")
    public CartResponse buyAgain(@AuthenticationPrincipal AuthenticatedUser principal,
                                 @PathVariable Long orderId) {
        return orderService.buyAgain(principal.id(), orderId);
    }
}
