package com.finpilot.backend.household.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

public class HouseholdInviteExpiredException extends SimpleApiException {

    public HouseholdInviteExpiredException(String message) {
        super(HttpStatus.GONE, "HOUSEHOLD_INVITE_EXPIRED", message);
    }
}
