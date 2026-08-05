package com.finpilot.backend.accountlinking.exception;

import com.finpilot.backend.common.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.UUID;

public class DuplicateAccountLinkException extends ApiException {

    private final UUID existingLinkedAccountId;

    public DuplicateAccountLinkException(UUID existingLinkedAccountId) {
        super("This account is already linked");
        this.existingLinkedAccountId = existingLinkedAccountId;
    }

    public UUID getExistingLinkedAccountId() {
        return existingLinkedAccountId;
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.CONFLICT;
    }

    @Override
    public String errorCode() {
        return "ACCOUNT_ALREADY_LINKED";
    }

    @Override
    public Map<String, Object> extraFields() {
        return Map.of("existingLinkedAccountId", existingLinkedAccountId);
    }
}
