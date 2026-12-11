package com.bookworm.dto;

import java.util.List;

public record CartResponse(Long id, List<CartItemResponse> items, PricingResponse pricing) {
}
