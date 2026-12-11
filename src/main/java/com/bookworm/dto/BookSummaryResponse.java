package com.bookworm.dto;

import com.bookworm.entity.BookFormat;
import java.math.BigDecimal;
import java.util.List;

public record BookSummaryResponse(
        Long id,
        String title,
        String isbn,
        List<AuthorResponse> authors,
        BigDecimal price,
        BookFormat format,
        String language,
        BigDecimal averageRating,
        int ratingCount,
        String coverImageUrl,
        boolean inStock) {
}
