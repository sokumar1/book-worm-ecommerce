package com.bookworm.exception;

import lombok.Getter;

/** Expected, client-facing failure. Mapped to an RFC 7807 response by {@link GlobalExceptionHandler}. */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
