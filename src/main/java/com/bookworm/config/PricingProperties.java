package com.bookworm.config;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bookworm.pricing")
public record PricingProperties(BigDecimal taxRate, BigDecimal pointValue, int spendPerPoint,
                                Map<String, Integer> coupons) {

    public PricingProperties {
        taxRate = taxRate != null ? taxRate : new BigDecimal("0.08");
        pointValue = pointValue != null ? pointValue : new BigDecimal("0.10");
        spendPerPoint = spendPerPoint > 0 ? spendPerPoint : 10;
        // coupon codes are case-insensitive: normalise keys to upper case
        coupons = coupons == null ? Map.of() : coupons.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(e -> e.getKey().toUpperCase(Locale.ROOT), Map.Entry::getValue));
    }
}
