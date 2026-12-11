package com.bookworm.repository;

import com.bookworm.dto.BookSearchCriteria;
import com.bookworm.entity.Author;
import com.bookworm.entity.Book;
import com.bookworm.entity.Category;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

/** Dynamic catalog filters. Collection filters use correlated EXISTS so rows never duplicate and paging stays in SQL. */
public final class BookSpecifications {

    private static final char ESCAPE = '\\';

    private BookSpecifications() {
    }

    public static Specification<Book> matching(BookSearchCriteria criteria) {
        List<Specification<Book>> specs = new ArrayList<>();
        if (StringUtils.hasText(criteria.q())) {
            specs.add(keyword(criteria.q().trim()));
        }
        if (StringUtils.hasText(criteria.category())) {
            specs.add(inCategory(criteria.category().trim().toLowerCase(Locale.ROOT)));
        }
        if (StringUtils.hasText(criteria.language())) {
            String language = criteria.language().trim().toLowerCase(Locale.ROOT);
            specs.add((root, query, cb) -> cb.equal(cb.lower(root.<String>get("language")), language));
        }
        if (criteria.format() != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("format"), criteria.format()));
        }
        if (criteria.minPrice() != null) {
            specs.add((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.<BigDecimal>get("price"), criteria.minPrice()));
        }
        if (criteria.maxPrice() != null) {
            specs.add((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.<BigDecimal>get("price"), criteria.maxPrice()));
        }
        return Specification.allOf(specs);
    }

    private static Specification<Book> keyword(String q) {
        String pattern = "%" + escapeLike(q.toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> {
            Subquery<Integer> authorMatch = query.subquery(Integer.class);
            Root<Book> correlated = authorMatch.correlate(root);
            Join<Book, Author> author = correlated.join("authors");
            authorMatch.select(cb.literal(1))
                    .where(cb.like(cb.lower(author.<String>get("name")), pattern, ESCAPE));
            return cb.or(
                    cb.like(cb.lower(root.<String>get("title")), pattern, ESCAPE),
                    cb.like(cb.lower(root.<String>get("isbn")), pattern, ESCAPE),
                    cb.exists(authorMatch));
        };
    }

    private static Specification<Book> inCategory(String slug) {
        return (root, query, cb) -> {
            Subquery<Integer> categoryMatch = query.subquery(Integer.class);
            Root<Book> correlated = categoryMatch.correlate(root);
            Join<Book, Category> category = correlated.join("categories");
            categoryMatch.select(cb.literal(1)).where(cb.equal(category.get("slug"), slug));
            return cb.exists(categoryMatch);
        };
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
