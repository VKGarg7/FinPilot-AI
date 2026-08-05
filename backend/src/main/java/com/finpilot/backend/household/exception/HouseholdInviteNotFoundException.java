package com.finpilot.backend.household.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

public class HouseholdInviteNotFoundException extends SimpleApiException {

    public HouseholdInviteNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "HOUSEHOLD_INVITE_NOT_FOUND", message);
    }
}
