package com.finpilot.backend.persona.exception;

import com.finpilot.backend.common.exception.ApiException;
import org.springframework.http.HttpStatus;

public class InvalidPersonaSelectionException extends ApiException {

    public InvalidPersonaSelectionException(String message) {
        super(message);
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.UNPROCESSABLE_ENTITY;
    }

    @Override
    public String errorCode() {
        return "INVALID_PERSONA_SELECTION";
    }
}
