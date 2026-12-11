package com.bookworm.controller;

import com.bookworm.config.AuthenticatedUser;
import com.bookworm.dto.CartItemRequest;
import com.bookworm.dto.CartItemUpdateRequest;
import com.bookworm.dto.CartResponse;
import com.bookworm.service.CartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Cart")
@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponse getCart(@AuthenticationPrincipal AuthenticatedUser principal,
                                @RequestParam(required = false) @Size(max = 40) String couponCode,
                                @RequestParam(defaultValue = "0") @Min(0) int pointsToRedeem) {
        return cartService.getCart(principal.id(), couponCode, pointsToRedeem);
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal AuthenticatedUser principal) {
        cartService.clear(principal.id());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(@AuthenticationPrincipal AuthenticatedUser principal,
                                                @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.created(URI.create("/api/v1/cart"))
                .body(cartService.addItem(principal.id(), request));
    }

    @PutMapping("/items/{itemId}")
    public CartResponse updateItem(@AuthenticationPrincipal AuthenticatedUser principal,
                                   @PathVariable Long itemId,
                                   @Valid @RequestBody CartItemUpdateRequest request) {
        return cartService.updateItem(principal.id(), itemId, request);
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse removeItem(@AuthenticationPrincipal AuthenticatedUser principal,
                                   @PathVariable Long itemId) {
        return cartService.removeItem(principal.id(), itemId);
    }
}
