package com.bookworm.service;

import com.bookworm.dto.BookDetailResponse;
import com.bookworm.dto.BookSearchCriteria;
import com.bookworm.dto.BookSummaryResponse;
import com.bookworm.dto.CategoryResponse;
import com.bookworm.dto.PageResponse;
import com.bookworm.dto.ReviewRequest;
import com.bookworm.dto.ReviewResponse;
import java.util.List;

public interface CatalogService {

    List<CategoryResponse> listCategories();

    PageResponse<BookSummaryResponse> searchBooks(BookSearchCriteria criteria, int page, int size);

    BookDetailResponse getBook(Long bookId);

    List<BookSummaryResponse> relatedBooks(Long bookId, int limit);

    PageResponse<ReviewResponse> listReviews(Long bookId, int page, int size);

    ReviewResponse createReview(Long userId, Long bookId, ReviewRequest request);
}
