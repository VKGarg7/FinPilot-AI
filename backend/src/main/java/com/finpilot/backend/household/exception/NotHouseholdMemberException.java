package com.finpilot.backend.household.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

public class NotHouseholdMemberException extends SimpleApiException {

    public NotHouseholdMemberException(String message) {
        super(HttpStatus.FORBIDDEN, "NOT_HOUSEHOLD_MEMBER", message);
    }
}
