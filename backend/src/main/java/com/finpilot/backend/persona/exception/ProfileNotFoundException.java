package com.finpilot.backend.persona.exception;

import com.finpilot.backend.common.exception.ApiException;
import org.springframework.http.HttpStatus;

public class ProfileNotFoundException extends ApiException {

    public ProfileNotFoundException(String message) {
        super(message);
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.NOT_FOUND;
    }

    @Override
    public String errorCode() {
        return "PROFILE_NOT_FOUND";
    }
}
