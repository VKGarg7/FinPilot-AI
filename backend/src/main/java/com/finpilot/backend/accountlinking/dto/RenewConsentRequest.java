package com.finpilot.backend.accountlinking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RenewConsentRequest(@Min(1) @Max(36) @NotNull Integer consentDurationMonths) {
}
