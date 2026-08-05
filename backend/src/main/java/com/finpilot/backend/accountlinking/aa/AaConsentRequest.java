package com.finpilot.backend.accountlinking.aa;

import com.finpilot.backend.accountlinking.domain.ConsentScope;

import java.util.UUID;

public record AaConsentRequest(UUID userId, String institutionId, ConsentScope scope, int lookbackPeriodMonths,
                                int consentDurationMonths) {
}
