package com.finpilot.backend.common.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Single handler for every {@link ApiException} across feature modules, replacing the
 * repeated per-module @RestControllerAdvice classes that each mapped one exception type
 * to one {error, message} body. Feature modules only need to define their exception
 * classes (status + code + optional extra fields) - not a handler.
 */
@RestControllerAdvice
public class GlobalApiExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> handleApiException(ApiException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", ex.errorCode());
        body.put("message", ex.getMessage());
        body.putAll(ex.extraFields());
        return ResponseEntity.status(ex.status()).body(body);
    }
}
