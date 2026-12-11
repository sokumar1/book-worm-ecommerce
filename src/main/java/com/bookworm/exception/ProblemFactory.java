package com.bookworm.exception;

import com.bookworm.dto.FieldViolation;
import com.bookworm.dto.ProblemResponse;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/** Builds RFC 7807 payloads. Shared by the exception handler and the security entry points. */
public final class ProblemFactory {

    private ProblemFactory() {
    }

    public static ProblemResponse create(ErrorCode code, String detail, String instance) {
        return create(code, code.status(), detail, instance, null, null);
    }

    public static ProblemResponse create(ErrorCode code, HttpStatusCode status, String detail, String instance,
                                         List<FieldViolation> errors, Long paymentId) {
        HttpStatus resolved = HttpStatus.resolve(status.value());
        String title = resolved != null ? resolved.getReasonPhrase() : "Error";
        return new ProblemResponse(code.type(), title, status.value(), detail, instance, code.name(),
                Instant.now(), errors == null || errors.isEmpty() ? null : errors, paymentId);
    }
}
