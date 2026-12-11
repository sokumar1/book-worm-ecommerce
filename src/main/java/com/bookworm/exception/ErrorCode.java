package com.bookworm.exception;

import org.springframework.http.HttpStatus;

/** Machine-readable error codes; each carries the HTTP status it maps to. */
public enum ErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST),
    INVALID_PRICE_RANGE(HttpStatus.BAD_REQUEST),
    PAYMENT_DETAILS_INVALID(HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED),
    PAYMENT_DECLINED(HttpStatus.PAYMENT_REQUIRED),
    FORBIDDEN(HttpStatus.FORBIDDEN),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED),
    NOT_ACCEPTABLE(HttpStatus.NOT_ACCEPTABLE),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    EMAIL_ALREADY_REGISTERED(HttpStatus.CONFLICT),
    REVIEW_ALREADY_EXISTS(HttpStatus.CONFLICT),
    ORDER_NOT_CANCELLABLE(HttpStatus.CONFLICT),
    ORDER_NOT_PAYABLE(HttpStatus.CONFLICT),
    CONCURRENT_MODIFICATION(HttpStatus.CONFLICT),
    DATA_CONFLICT(HttpStatus.CONFLICT),
    EMPTY_CART(HttpStatus.UNPROCESSABLE_ENTITY),
    OUT_OF_STOCK(HttpStatus.UNPROCESSABLE_ENTITY),
    INVALID_COUPON(HttpStatus.UNPROCESSABLE_ENTITY),
    INSUFFICIENT_GIFT_POINTS(HttpStatus.UNPROCESSABLE_ENTITY),
    GIFT_POINTS_EXCEED_PAYABLE(HttpStatus.UNPROCESSABLE_ENTITY),
    CANCELLATION_WINDOW_EXPIRED(HttpStatus.UNPROCESSABLE_ENTITY),
    QUANTITY_LIMIT_EXCEEDED(HttpStatus.UNPROCESSABLE_ENTITY),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }

    /** e.g. {@code urn:bookworm:problem:order-not-cancellable}. */
    public String type() {
        return "urn:bookworm:problem:" + name().toLowerCase().replace('_', '-');
    }
}
