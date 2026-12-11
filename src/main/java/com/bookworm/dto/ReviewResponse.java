package com.bookworm.dto;

import java.time.Instant;

public record ReviewResponse(
        Long id,
        Long bookId,
        Long userId,
        String reviewerName,
        int rating,
        String comment,
        Instant createdAt) {
}
