package com.finpilot.backend.household.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

public class HouseholdNotFoundException extends SimpleApiException {

    public HouseholdNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "HOUSEHOLD_NOT_FOUND", message);
    }
}
