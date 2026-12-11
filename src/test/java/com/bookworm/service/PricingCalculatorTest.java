package com.bookworm.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bookworm.config.PricingProperties;
import com.bookworm.dto.PricingResponse;
import com.bookworm.exception.BusinessException;
import com.bookworm.exception.ErrorCode;
import com.bookworm.service.support.PricingCalculator;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PricingCalculatorTest {

    private final PricingCalculator calculator = new PricingCalculator(
            new PricingProperties(new BigDecimal("0.08"), new BigDecimal("0.10"), 10,
                    Map.of("WELCOME10", 10, "BOOKWORM20", 20)));

    @Test
    void appliesCouponPointsAndTaxInOrder() {
        // subtotal 100.00 - coupon 10.00 - points 5.00 (50 x 0.10) = 85.00; tax 6.80; total 91.80
        PricingResponse pricing = calculator.calculate(new BigDecimal("100.00"), "welcome10", 50, 100);

        assertThat(pricing.subtotal()).isEqualByComparingTo("100.00");
        assertThat(pricing.couponCode()).isEqualTo("WELCOME10");
        assertThat(pricing.couponDiscount()).isEqualByComparingTo("10.00");
        assertThat(pricing.pointsDiscount()).isEqualByComparingTo("5.00");
        assertThat(pricing.taxAmount()).isEqualByComparingTo("6.80");
        assertThat(pricing.total()).isEqualByComparingTo("91.80");
    }

    @Test
    void withoutCouponOrPointsOnlyTaxIsAdded() {
        PricingResponse pricing = calculator.calculate(new BigDecimal("29.99"), null, 0, 0);

        assertThat(pricing.couponCode()).isNull();
        assertThat(pricing.taxAmount()).isEqualByComparingTo("2.40");   // 2.3992 -> 2.40 HALF_UP
        assertThat(pricing.total()).isEqualByComparingTo("32.39");
    }

    @Test
    void rejectsUnknownCoupon() {
        assertThatThrownBy(() -> calculator.calculate(new BigDecimal("10"), "NOPE", 0, 0))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.INVALID_COUPON));
    }

    @Test
    void rejectsRedeemingMoreThanAvailablePoints() {
        assertThatThrownBy(() -> calculator.calculate(new BigDecimal("100"), null, 11, 10))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.INSUFFICIENT_GIFT_POINTS));
    }

    @Test
    void rejectsPointsWorthMoreThanPayableAmount() {
        // 100 points = 10.00 but subtotal is only 5.00
        assertThatThrownBy(() -> calculator.calculate(new BigDecimal("5.00"), null, 100, 100))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.GIFT_POINTS_EXCEED_PAYABLE));
    }

    @Test
    void earnsOnePointPerTenSpentRoundedDown() {
        assertThat(calculator.pointsEarned(new BigDecimal("91.80"))).isEqualTo(9);
        assertThat(calculator.pointsEarned(new BigDecimal("9.99"))).isZero();
    }
}
