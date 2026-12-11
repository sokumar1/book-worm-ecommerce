package com.bookworm.service.impl;

import com.bookworm.dto.BookDetailResponse;
import com.bookworm.dto.BookSearchCriteria;
import com.bookworm.dto.BookSort;
import com.bookworm.dto.BookSummaryResponse;
import com.bookworm.dto.CategoryResponse;
import com.bookworm.dto.PageResponse;
import com.bookworm.dto.ReviewRequest;
import com.bookworm.dto.ReviewResponse;
import com.bookworm.entity.Book;
import com.bookworm.entity.Category;
import com.bookworm.entity.Review;
import com.bookworm.exception.BusinessException;
import com.bookworm.exception.ErrorCode;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.mapper.BookMapper;
import com.bookworm.mapper.ReviewMapper;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.BookSpecifications;
import com.bookworm.repository.CategoryRepository;
import com.bookworm.repository.ReviewRepository;
import com.bookworm.service.CatalogService;
import com.bookworm.service.support.UserLoader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogServiceImpl implements CatalogService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;
    private final BookMapper bookMapper;
    private final ReviewMapper reviewMapper;
    private final UserLoader userLoader;

    @Override
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findAllByOrderByNameAsc().stream().map(bookMapper::toCategory).toList();
    }

    @Override
    public PageResponse<BookSummaryResponse> searchBooks(BookSearchCriteria criteria, int page, int size) {
        if (criteria.minPrice() != null && criteria.maxPrice() != null
                && criteria.minPrice().compareTo(criteria.maxPrice()) > 0) {
            throw new BusinessException(ErrorCode.INVALID_PRICE_RANGE, "minPrice must not be greater than maxPrice.");
        }
        BookSort sort = criteria.sort() != null ? criteria.sort() : BookSort.RELEVANCE;
        var result = bookRepository.findAll(BookSpecifications.matching(criteria),
                PageRequest.of(page, size, sort.toSort()));
        return PageResponse.from(result, bookMapper::toSummary);
    }

    @Override
    public BookDetailResponse getBook(Long bookId) {
        return bookMapper.toDetail(requireBook(bookId));
    }

    @Override
    public List<BookSummaryResponse> relatedBooks(Long bookId, int limit) {
        Book book = requireBook(bookId);
        Set<Long> categoryIds = book.getCategories().stream().map(Category::getId)
                .collect(java.util.stream.Collectors.toSet());
        List<Long> exclude = List.of(book.getId());
        List<Book> related = categoryIds.isEmpty()
                ? bookRepository.findTopRatedExcluding(exclude, PageRequest.of(0, limit))
                : bookRepository.findInCategoriesExcluding(categoryIds, exclude, PageRequest.of(0, limit));
        return bookMapper.toSummaries(related);
    }

    @Override
    public PageResponse<ReviewResponse> listReviews(Long bookId, int page, int size) {
        requireBook(bookId);
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        return PageResponse.from(reviewRepository.findByBookId(bookId, pageable), reviewMapper::toResponse);
    }

    @Override
    @Transactional
    public ReviewResponse createReview(Long userId, Long bookId, ReviewRequest request) {
        // Row lock serialises concurrent reviews so the rating aggregate stays consistent.
        Book book = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book", bookId));
        if (reviewRepository.existsByBookIdAndUserId(bookId, userId)) {
            throw new BusinessException(ErrorCode.REVIEW_ALREADY_EXISTS, "You have already reviewed this book.");
        }
        Review review = new Review();
        review.setBook(book);
        review.setUser(userLoader.require(userId));
        review.setRating(request.rating());
        review.setComment(request.comment() == null || request.comment().isBlank() ? null : request.comment().trim());
        review = reviewRepository.saveAndFlush(review);

        book.setRatingCount((int) reviewRepository.countByBookId(bookId));
        book.setAverageRating(BigDecimal.valueOf(reviewRepository.averageRatingByBookId(bookId))
                .setScale(2, RoundingMode.HALF_UP));
        return reviewMapper.toResponse(review);
    }

    private Book requireBook(Long bookId) {
        return bookRepository.findById(bookId).orElseThrow(() -> new ResourceNotFoundException("Book", bookId));
    }
}
