package com.finpilot.backend.accountlinking.aa;

/**
 * Result of kicking off a consent request with the Account Aggregator. The user is
 * redirected to {@code authenticationRedirectUrl}, which is the bank/AA's own
 * authentication surface — FinPilot AI never sees or stores bank credentials.
 */
public record AaConsentInitiation(String aaConsentHandle, String authenticationRedirectUrl) {
}
