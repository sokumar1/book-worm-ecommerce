package com.bookworm.service;

import com.bookworm.dto.CartItemRequest;
import com.bookworm.dto.CartItemUpdateRequest;
import com.bookworm.dto.CartResponse;
import java.util.Map;

public interface CartService {

    /** Returns the active cart; {@code couponCode}/{@code pointsToRedeem} only influence the priced preview. */
    CartResponse getCart(Long userId, String couponCode, int pointsToRedeem);

    CartResponse addItem(Long userId, CartItemRequest request);

    CartResponse updateItem(Long userId, Long itemId, CartItemUpdateRequest request);

    CartResponse removeItem(Long userId, Long itemId);

    void clear(Long userId);

    /**
     * Adds {@code quantitiesByBookId} to the cart, silently skipping unavailable books and capping each line
     * at the per-line limit and the available stock.
     */
    CartResponse mergeItems(Long userId, Map<Long, Integer> quantitiesByBookId);
}
