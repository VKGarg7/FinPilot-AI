package com.finpilot.backend.accountlinking.dto;

import com.finpilot.backend.accountlinking.domain.ConsentScope;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InitiateConsentRequest(
        @NotBlank String institutionId,
        @NotNull ConsentScope scope,
        @Min(1) @Max(60) Integer lookbackPeriodMonths,
        @Min(1) @Max(36) Integer consentDurationMonths
) {
}
