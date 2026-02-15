package org.challenge.policyservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String POLICY_EX = "POLICY_RULE";

    public record ErrorResponse(Instant timestamp, String code, String message, String path) {
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(NotFoundException ex, ServerWebExchange exchange) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                Instant.now(),
                NOT_FOUND,
                ex.getMessage(),
                exchange.getRequest().getPath().value()));
    }

    @ExceptionHandler(PolicyException.class)
    public ResponseEntity<ErrorResponse> notFound(PolicyException ex, ServerWebExchange exchange) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                Instant.now(),
                POLICY_EX,
                ex.getMessage(),
                exchange.getRequest().getPath().value()));
    }
}
