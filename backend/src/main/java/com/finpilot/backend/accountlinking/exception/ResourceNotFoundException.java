package com.finpilot.backend.accountlinking.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends SimpleApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
    }
}
