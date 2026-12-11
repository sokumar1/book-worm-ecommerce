package com.bookworm.controller;

import com.bookworm.config.AuthenticatedUser;
import com.bookworm.dto.PaymentRequest;
import com.bookworm.dto.PaymentResponse;
import com.bookworm.service.PaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Payments")
@RestController
@RequestMapping("/api/v1/orders/{orderId}/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> payOrder(@AuthenticationPrincipal AuthenticatedUser principal,
                                                    @PathVariable Long orderId,
                                                    @Valid @RequestBody PaymentRequest request) {
        PaymentResponse payment = paymentService.payOrder(principal.id(), orderId, request);
        return ResponseEntity.created(URI.create("/api/v1/orders/" + orderId + "/payments")).body(payment);
    }

    @GetMapping
    public List<PaymentResponse> listPayments(@AuthenticationPrincipal AuthenticatedUser principal,
                                              @PathVariable Long orderId) {
        return paymentService.listPayments(principal.id(), orderId);
    }
}
