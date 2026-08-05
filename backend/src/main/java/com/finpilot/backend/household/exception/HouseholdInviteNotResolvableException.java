package com.finpilot.backend.household.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

/** The invite's contact doesn't resolve to a valid recipient (validation rule). */
public class HouseholdInviteNotResolvableException extends SimpleApiException {

    public HouseholdInviteNotResolvableException(String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "HOUSEHOLD_INVITE_NOT_RESOLVABLE", message);
    }
}
