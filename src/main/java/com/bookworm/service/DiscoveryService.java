package com.bookworm.service;

import com.bookworm.dto.BookSummaryResponse;
import java.util.List;

public interface DiscoveryService {

    /** Personalised by the categories of previously purchased books; falls back to top rated. */
    List<BookSummaryResponse> recommendedForYou(Long userId, int limit);

    /** Units sold in the last 30 days (non-cancelled orders), topped up with top rated books. */
    List<BookSummaryResponse> bestsellersThisMonth(int limit);

    List<BookSummaryResponse> newLaunches(int limit);
}
