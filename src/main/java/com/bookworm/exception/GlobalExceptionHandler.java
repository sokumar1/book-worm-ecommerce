package com.bookworm.exception;

import com.bookworm.dto.FieldViolation;
import com.bookworm.dto.ProblemResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Single place that turns every failure into an RFC 7807 {@code application/problem+json} payload
 * ({@link ProblemResponse}). Spring MVC's own exceptions are routed through
 * {@link #handleExceptionInternal} so they share the same shape.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // ------------------------------------------------------------------ domain errors

    @ExceptionHandler(PaymentDeclinedException.class)
    public ResponseEntity<ProblemResponse> handlePaymentDeclined(PaymentDeclinedException ex, HttpServletRequest request) {
        return respond(ex.getErrorCode(), ex.getMessage(), request.getRequestURI(), null, ex.getPaymentId());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemResponse> handleBusiness(BusinessException ex, HttpServletRequest request) {
        return respond(ex.getErrorCode(), ex.getMessage(), request.getRequestURI(), null, null);
    }

    // ------------------------------------------------------------------ persistence errors

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ProblemResponse> handleOptimisticLock(ObjectOptimisticLockingFailureException ex,
                                                                HttpServletRequest request) {
        log.warn("Optimistic lock conflict on {}: {}", request.getRequestURI(), ex.getMessage());
        return respond(ErrorCode.CONCURRENT_MODIFICATION,
                "The resource was modified by another request. Please retry.", request.getRequestURI(), null, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemResponse> handleDataIntegrity(DataIntegrityViolationException ex,
                                                               HttpServletRequest request) {
        log.warn("Data integrity violation on {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return respond(ErrorCode.DATA_CONFLICT, "The request conflicts with existing data.",
                request.getRequestURI(), null, null);
    }

    // ------------------------------------------------------------------ validation

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemResponse> handleConstraintViolation(ConstraintViolationException ex,
                                                                     HttpServletRequest request) {
        List<FieldViolation> errors = ex.getConstraintViolations().stream()
                .map(v -> new FieldViolation(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return respond(ErrorCode.VALIDATION_ERROR, "Request validation failed", request.getRequestURI(), errors, null);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        List<FieldViolation> errors = ex.getBindingResult().getAllErrors().stream()
                .map(e -> new FieldViolation(
                        e instanceof FieldError fe ? fe.getField() : e.getObjectName(), e.getDefaultMessage()))
                .toList();
        return validationFailure(errors, headers, request, ex);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                            HttpHeaders headers, HttpStatusCode status,
                                                                            WebRequest request) {
        List<FieldViolation> errors = ex.getParameterValidationResults().stream()
                .flatMap(result -> {
                    String parameter = result.getMethodParameter().getParameterName();
                    return result.getResolvableErrors().stream().map(e -> new FieldViolation(
                            e instanceof FieldError fe ? fe.getField() : (parameter != null ? parameter : "parameter"),
                            e.getDefaultMessage()));
                })
                .toList();
        return validationFailure(errors, headers, request, ex);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
                                                        HttpStatusCode status, WebRequest request) {
        String expected = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "a valid value";
        List<FieldViolation> errors = List.of(new FieldViolation(
                ex.getPropertyName() != null ? ex.getPropertyName() : "parameter",
                "Invalid value '" + ex.getValue() + "'; expected " + expected));
        return validationFailure(errors, headers, request, ex);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        ProblemResponse body = ProblemFactory.create(ErrorCode.MALFORMED_REQUEST, HttpStatus.BAD_REQUEST,
                "Malformed or unreadable request body", instance(request), null, null);
        return handleExceptionInternal(ex, body, headers, HttpStatus.BAD_REQUEST, request);
    }

    // ------------------------------------------------------------------ security (when thrown from controllers)

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemResponse> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return respond(ErrorCode.UNAUTHORIZED, "Authentication is required to access this resource.",
                request.getRequestURI(), null, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return respond(ErrorCode.FORBIDDEN, "You do not have permission to access this resource.",
                request.getRequestURI(), null, null);
    }

    // ------------------------------------------------------------------ catch-all

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return respond(ErrorCode.INTERNAL_ERROR, "An unexpected error occurred.", request.getRequestURI(), null, null);
    }

    /** Funnel for all remaining Spring MVC exceptions (404, 405, 406, 415, missing parameters, ...). */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        HttpHeaders problemHeaders = new HttpHeaders();
        if (headers != null) {
            problemHeaders.addAll(headers);
        }
        problemHeaders.setContentType(MediaType.APPLICATION_PROBLEM_JSON);

        if (body instanceof ProblemResponse) {
            return super.handleExceptionInternal(ex, body, problemHeaders, statusCode, request);
        }
        if (statusCode.is5xxServerError()) {
            log.error("Server error on {}", instance(request), ex);
        }
        String detail = ex instanceof ErrorResponse er && statusCode.is4xxClientError()
                ? er.getBody().getDetail()
                : "The request could not be processed.";
        ProblemResponse problem = ProblemFactory.create(codeFor(statusCode), statusCode, detail, instance(request),
                null, null);
        return super.handleExceptionInternal(ex, problem, problemHeaders, statusCode, request);
    }

    // ------------------------------------------------------------------ helpers

    private ResponseEntity<Object> validationFailure(List<FieldViolation> errors, HttpHeaders headers,
                                                     WebRequest request, Exception ex) {
        ProblemResponse body = ProblemFactory.create(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST,
                "Request validation failed", instance(request), errors, null);
        return handleExceptionInternal(ex, body, headers, HttpStatus.BAD_REQUEST, request);
    }

    private static ResponseEntity<ProblemResponse> respond(ErrorCode code, String detail, String instance,
                                                           List<FieldViolation> errors, Long paymentId) {
        ProblemResponse body = ProblemFactory.create(code, code.status(), detail, instance, errors, paymentId);
        return ResponseEntity.status(code.status())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body);
    }

    private static ErrorCode codeFor(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> ErrorCode.NOT_FOUND;
            case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
            case 406 -> ErrorCode.NOT_ACCEPTABLE;
            case 415 -> ErrorCode.UNSUPPORTED_MEDIA_TYPE;
            default -> status.is5xxServerError() ? ErrorCode.INTERNAL_ERROR : ErrorCode.MALFORMED_REQUEST;
        };
    }

    private static String instance(WebRequest request) {
        return request instanceof ServletWebRequest swr ? swr.getRequest().getRequestURI() : null;
    }
}
