package com.bookworm.dto;

import com.bookworm.entity.BookFormat;
import java.math.BigDecimal;

/** Normalised search parameters for the catalog. */
public record BookSearchCriteria(
        String q,
        String category,
        String language,
        BookFormat format,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BookSort sort) {
}
