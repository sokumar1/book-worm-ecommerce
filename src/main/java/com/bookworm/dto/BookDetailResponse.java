package com.bookworm.dto;

import com.bookworm.entity.BookFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** {@link BookSummaryResponse} fields plus detail-only fields (flattened form of the spec's allOf). */
public record BookDetailResponse(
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
        boolean inStock,
        String description,
        String publisher,
        LocalDate publishedDate,
        Integer pageCount,
        int stockQuantity,
        List<CategoryResponse> categories) {
}
