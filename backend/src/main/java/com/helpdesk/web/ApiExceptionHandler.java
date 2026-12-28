package com.helpdesk.web;

import com.helpdesk.domain.PermissionDeniedException;
import com.helpdesk.service.TicketNotFoundException;
import com.helpdesk.web.ApiDtos.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Maps domain outcomes to HTTP status codes (FS-1, FS-2 failure post-conditions). */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler({
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    ResponseEntity<ApiError> badRequest(Exception e) {
        String message;
        if (e instanceof HttpMessageNotReadableException) {
            message = "Request body is missing or malformed";
        } else if (e instanceof MethodArgumentTypeMismatchException mismatch) {
            message = "Invalid value for parameter '" + mismatch.getName() + "': " + mismatch.getValue();
        } else {
            message = e.getMessage();
        }
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(UnknownUserException.class)
    ResponseEntity<ApiError> unauthorized(UnknownUserException e) {
        return error(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(PermissionDeniedException.class)
    ResponseEntity<ApiError> forbidden(PermissionDeniedException e) {
        return error(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(TicketNotFoundException.class)
    ResponseEntity<ApiError> notFound(TicketNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<ApiError> conflict(IllegalStateException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> unexpected(Exception e) {
        if (e instanceof org.springframework.web.ErrorResponse framework) {
            // Framework errors (unknown path 404, wrong method 405, ...) keep their own status (D-08)
            HttpStatus status = HttpStatus.valueOf(framework.getStatusCode().value());
            return error(status, status.getReasonPhrase());
        }
        log.error("Unexpected error", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error; see server log");
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String message) {
        if (status.is4xxClientError()) {
            // Rejected requests are logged without request bodies (no personal data in logs)
            log.warn("Request rejected: {} {}", status.value(), message);
        }
        return ResponseEntity.status(status).body(new ApiError(status.value(), status.getReasonPhrase(), message));
    }
}