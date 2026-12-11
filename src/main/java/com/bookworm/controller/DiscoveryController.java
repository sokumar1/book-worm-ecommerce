package com.bookworm.controller;

import com.bookworm.config.AuthenticatedUser;
import com.bookworm.dto.BookSummaryResponse;
import com.bookworm.service.DiscoveryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Discovery")
@RestController
@RequestMapping("/api/v1/home")
@RequiredArgsConstructor
public class DiscoveryController {

    private static final CacheControl PUBLIC_CACHE = CacheControl.maxAge(Duration.ofSeconds(60)).cachePublic();

    private final DiscoveryService discoveryService;

    @GetMapping("/recommended")
    public List<BookSummaryResponse> recommended(@AuthenticationPrincipal AuthenticatedUser principal,
                                                 @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {
        return discoveryService.recommendedForYou(principal.id(), limit);
    }

    @GetMapping("/bestsellers")
    public ResponseEntity<List<BookSummaryResponse>> bestsellers(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {
        return ResponseEntity.ok().cacheControl(PUBLIC_CACHE).body(discoveryService.bestsellersThisMonth(limit));
    }

    @GetMapping("/new-launches")
    public ResponseEntity<List<BookSummaryResponse>> newLaunches(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {
        return ResponseEntity.ok().cacheControl(PUBLIC_CACHE).body(discoveryService.newLaunches(limit));
    }
}
