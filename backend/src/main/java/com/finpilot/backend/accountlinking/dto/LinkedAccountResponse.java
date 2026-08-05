package com.finpilot.backend.accountlinking.dto;

import com.finpilot.backend.accountlinking.domain.AccountType;
import com.finpilot.backend.accountlinking.domain.LinkedAccount;
import com.finpilot.backend.accountlinking.domain.LinkedAccountStatus;

import java.time.Instant;
import java.util.UUID;

public record LinkedAccountResponse(
        UUID id,
        String institutionId,
        String maskedAccountNumber,
        AccountType accountType,
        LinkedAccountStatus status,
        Instant lastSyncedAt,
        Instant linkedAt,
        UUID consentGrantId
) {
    public static LinkedAccountResponse from(LinkedAccount account) {
        return new LinkedAccountResponse(account.getId(), account.getInstitutionId(),
                account.getMaskedAccountNumber(), account.getAccountType(), account.getStatus(),
                account.getLastSyncedAt(), account.getLinkedAt(), account.getConsentGrantId());
    }
}
