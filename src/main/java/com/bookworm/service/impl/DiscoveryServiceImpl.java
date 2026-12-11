package com.bookworm.service.impl;

import com.bookworm.dto.BookSummaryResponse;
import com.bookworm.entity.Book;
import com.bookworm.entity.OrderStatus;
import com.bookworm.mapper.BookMapper;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.OrderItemRepository;
import com.bookworm.service.DiscoveryService;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiscoveryServiceImpl implements DiscoveryService {

    private static final Duration BESTSELLER_WINDOW = Duration.ofDays(30);
    private static final Long NO_ID = -1L;

    private final BookRepository bookRepository;
    private final OrderItemRepository orderItemRepository;
    private final BookMapper bookMapper;
    private final Clock clock;

    @Override
    public List<BookSummaryResponse> recommendedForYou(Long userId, int limit) {
        List<Long> categoryIds = orderItemRepository.findPurchasedCategoryIds(userId, OrderStatus.CANCELLED);
        Set<Long> purchased = new LinkedHashSet<>(
                orderItemRepository.findPurchasedBookIds(userId, OrderStatus.CANCELLED));

        List<Book> picks = new ArrayList<>();
        if (!categoryIds.isEmpty()) {
            picks.addAll(bookRepository.findInCategoriesExcluding(
                    categoryIds, nonEmpty(purchased), PageRequest.of(0, limit)));
        }
        topUp(picks, purchased, limit);
        return bookMapper.toSummaries(picks);
    }

    @Override
    public List<BookSummaryResponse> bestsellersThisMonth(int limit) {
        var since = clock.instant().minus(BESTSELLER_WINDOW);
        List<Long> rankedIds = orderItemRepository.findBestsellerBookIds(
                since, OrderStatus.CANCELLED, PageRequest.of(0, limit));

        Map<Long, Book> byId = bookRepository.findAllById(rankedIds).stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));
        List<Book> picks = new ArrayList<>(rankedIds.stream().map(byId::get).toList());
        topUp(picks, Set.of(), limit);
        return bookMapper.toSummaries(picks);
    }

    @Override
    public List<BookSummaryResponse> newLaunches(int limit) {
        List<Book> books = bookRepository.findAllByPublishedDateLessThanEqualOrderByPublishedDateDescIdDesc(
                LocalDate.now(clock), PageRequest.of(0, limit));
        return bookMapper.toSummaries(books);
    }

    /** Fills {@code picks} up to {@code limit} with the best rated books not already chosen or excluded. */
    private void topUp(List<Book> picks, Set<Long> alwaysExclude, int limit) {
        if (picks.size() >= limit) {
            return;
        }
        Set<Long> excluded = new LinkedHashSet<>(alwaysExclude);
        picks.forEach(b -> excluded.add(b.getId()));
        picks.addAll(bookRepository.findTopRatedExcluding(nonEmpty(excluded), PageRequest.of(0, limit - picks.size())));
    }

    private static Set<Long> nonEmpty(Set<Long> ids) {
        return ids.isEmpty() ? Set.of(NO_ID) : ids;
    }
}
