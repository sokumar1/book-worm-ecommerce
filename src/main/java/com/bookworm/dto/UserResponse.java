package com.bookworm.dto;

import java.time.Instant;

public record UserResponse(Long id, String fullName, String email, int giftPoints, Instant createdAt) {
}
