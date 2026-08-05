package com.finpilot.backend.accountlinking.dto;

import com.finpilot.backend.accountlinking.domain.AccountType;
import com.finpilot.backend.accountlinking.domain.ConsentGrant;
import com.finpilot.backend.accountlinking.domain.ConsentScope;
import com.finpilot.backend.accountlinking.domain.ConsentStatus;
import com.finpilot.backend.accountlinking.domain.LinkedAccount;
import com.finpilot.backend.accountlinking.domain.LinkedAccountStatus;

import java.time.Instant;
import java.util.UUID;

public record LinkedAccountDetailResponse(
        UUID id,
        String institutionId,
        String maskedAccountNumber,
        AccountType accountType,
        LinkedAccountStatus status,
        Instant lastSyncedAt,
        Instant linkedAt,
        UUID consentGrantId,
        ConsentScope consentScope,
        Integer lookbackPeriodMonths,
        Instant consentExpiresAt,
        ConsentStatus consentStatus,
        boolean renewalAvailable
) {
    public static LinkedAccountDetailResponse from(LinkedAccount account, ConsentGrant consent,
                                                     boolean renewalAvailable) {
        return new LinkedAccountDetailResponse(account.getId(), account.getInstitutionId(),
                account.getMaskedAccountNumber(), account.getAccountType(), account.getStatus(),
                account.getLastSyncedAt(), account.getLinkedAt(), consent.getId(), consent.getScope(),
                consent.getLookbackPeriodMonths(), consent.getExpiresAt(), consent.getStatus(),
                renewalAvailable);
    }
}
