package com.bookworm.dto;

import org.springframework.data.domain.Sort;

public enum BookSort {
    RELEVANCE,
    PRICE_ASC,
    PRICE_DESC,
    RATING,
    NEWEST;

    /** Every ordering ends with the id so pagination is deterministic. */
    public Sort toSort() {
        return switch (this) {
            case RELEVANCE -> Sort.by(Sort.Order.desc("ratingCount"), Sort.Order.desc("averageRating"), Sort.Order.asc("id"));
            case PRICE_ASC -> Sort.by(Sort.Order.asc("price"), Sort.Order.asc("id"));
            case PRICE_DESC -> Sort.by(Sort.Order.desc("price"), Sort.Order.asc("id"));
            case RATING -> Sort.by(Sort.Order.desc("averageRating"), Sort.Order.desc("ratingCount"), Sort.Order.asc("id"));
            case NEWEST -> Sort.by(Sort.Order.desc("publishedDate"), Sort.Order.desc("id"));
        };
    }
}
