package com.bookworm.dto;

import java.time.Instant;
import java.util.List;

/** RFC 7807 problem details plus Book Worm extension members ({@code code}, {@code errors}, {@code paymentId}). */
public record ProblemResponse(
        String type,
        String title,
        int status,
        String detail,
        String instance,
        String code,
        Instant timestamp,
        List<FieldViolation> errors,
        Long paymentId) {
}
