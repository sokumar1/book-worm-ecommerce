package com.bookworm.controller;

import com.bookworm.config.AuthenticatedUser;
import com.bookworm.dto.BookDetailResponse;
import com.bookworm.dto.BookSearchCriteria;
import com.bookworm.dto.BookSort;
import com.bookworm.dto.BookSummaryResponse;
import com.bookworm.dto.CategoryResponse;
import com.bookworm.dto.PageResponse;
import com.bookworm.dto.ReviewRequest;
import com.bookworm.dto.ReviewResponse;
import com.bookworm.entity.BookFormat;
import com.bookworm.service.CatalogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Catalog")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogController {

    private static final CacheControl PUBLIC_CACHE = CacheControl.maxAge(Duration.ofSeconds(60)).cachePublic();

    private final CatalogService catalogService;

    @GetMapping("/categories")
    public List<CategoryResponse> listCategories() {
        return catalogService.listCategories();
    }

    @GetMapping("/books")
    public PageResponse<BookSummaryResponse> searchBooks(
            @RequestParam(required = false) @Size(max = 100) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) BookFormat format,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal minPrice,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal maxPrice,
            @RequestParam(defaultValue = "RELEVANCE") BookSort sort,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return catalogService.searchBooks(
                new BookSearchCriteria(q, category, language, format, minPrice, maxPrice, sort), page, size);
    }

    @GetMapping("/books/{bookId}")
    public ResponseEntity<BookDetailResponse> getBook(@PathVariable Long bookId) {
        return ResponseEntity.ok().cacheControl(PUBLIC_CACHE).body(catalogService.getBook(bookId));
    }

    @GetMapping("/books/{bookId}/related")
    public ResponseEntity<List<BookSummaryResponse>> relatedBooks(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {
        return ResponseEntity.ok().cacheControl(PUBLIC_CACHE).body(catalogService.relatedBooks(bookId, limit));
    }

    @GetMapping("/books/{bookId}/reviews")
    public PageResponse<ReviewResponse> listReviews(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return catalogService.listReviews(bookId, page, size);
    }

    @PostMapping("/books/{bookId}/reviews")
    public ResponseEntity<ReviewResponse> createReview(@AuthenticationPrincipal AuthenticatedUser principal,
                                                       @PathVariable Long bookId,
                                                       @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(catalogService.createReview(principal.id(), bookId, request));
    }
}
