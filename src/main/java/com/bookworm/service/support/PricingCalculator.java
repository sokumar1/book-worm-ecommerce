package com.bookworm.service.support;

import com.bookworm.config.PricingProperties;
import com.bookworm.dto.PricingResponse;
import com.bookworm.exception.BusinessException;
import com.bookworm.exception.ErrorCode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Single source of truth for order maths (cart preview and checkout use the same code path).
 * <pre>
 * couponDiscount = subtotal * couponPercent / 100
 * pointsDiscount = points * pointValue
 * taxable        = subtotal - couponDiscount - pointsDiscount
 * tax            = taxable * taxRate
 * total          = taxable + tax
 * </pre>
 * All amounts are rounded HALF_UP to 2 decimals.
 */
@Component
@RequiredArgsConstructor
public class PricingCalculator {

    private static final int SCALE = 2;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final PricingProperties properties;

    public PricingResponse calculate(BigDecimal subtotal, String couponCode, int pointsToRedeem, int availablePoints) {
        subtotal = money(subtotal);

        String appliedCoupon = null;
        BigDecimal couponDiscount = money(BigDecimal.ZERO);
        if (couponCode != null && !couponCode.isBlank()) {
            appliedCoupon = couponCode.trim().toUpperCase(Locale.ROOT);
            Integer percent = properties.coupons().get(appliedCoupon);
            if (percent == null) {
                throw new BusinessException(ErrorCode.INVALID_COUPON,
                        "Coupon '" + couponCode.trim() + "' is not valid.");
            }
            couponDiscount = money(subtotal.multiply(BigDecimal.valueOf(percent)).divide(HUNDRED, SCALE + 2,
                    RoundingMode.HALF_UP));
        }

        if (pointsToRedeem > availablePoints) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_GIFT_POINTS,
                    "You have " + availablePoints + " gift points but tried to redeem " + pointsToRedeem + ".");
        }
        BigDecimal pointsDiscount = money(properties.pointValue().multiply(BigDecimal.valueOf(pointsToRedeem)));

        BigDecimal afterCoupon = subtotal.subtract(couponDiscount);
        if (pointsDiscount.compareTo(afterCoupon) > 0) {
            throw new BusinessException(ErrorCode.GIFT_POINTS_EXCEED_PAYABLE,
                    "Redeemed points (" + pointsDiscount + ") exceed the payable amount (" + afterCoupon + ").");
        }

        BigDecimal taxable = afterCoupon.subtract(pointsDiscount);
        BigDecimal tax = money(taxable.multiply(properties.taxRate()));
        BigDecimal total = taxable.add(tax);

        return new PricingResponse(subtotal, appliedCoupon, couponDiscount, pointsToRedeem, pointsDiscount, tax, total);
    }

    /** Gift points earned for a paid total: one point per {@code spendPerPoint} spent, rounded down. */
    public int pointsEarned(BigDecimal total) {
        return total.divideToIntegralValue(BigDecimal.valueOf(properties.spendPerPoint())).intValue();
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }
}
