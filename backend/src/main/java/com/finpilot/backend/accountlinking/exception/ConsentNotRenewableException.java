package com.finpilot.backend.accountlinking.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

public class ConsentNotRenewableException extends SimpleApiException {

    public ConsentNotRenewableException(String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "CONSENT_NOT_RENEWABLE", message);
    }
}
