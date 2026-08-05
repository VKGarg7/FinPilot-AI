package com.finpilot.backend.accountlinking.aa;

import java.util.List;

/**
 * Boundary to the Account Aggregator / Open Banking network. The technical integration
 * with the AA network is explicitly out of scope for Ticket 1.1 (FPROF-001) — this
 * interface exists so the consent/linking business flow can be built and tested against
 * a stub today and swapped for a real AA sandbox client later without touching callers.
 */
public interface AccountAggregatorClient {

    AaConsentInitiation initiateConsent(AaConsentRequest request);

    /**
     * Performs the initial data pull for a fulfilled consent handle. Throws
     * {@link AaFetchFailedException} on aggregator/bank-side failure so callers can
     * distinguish "sync failed, retry" from a successful empty result.
     */
    List<AaFetchedAccount> fetchInitialAccounts(String aaConsentHandle);

    void revokeConsent(String aaConsentHandle);
}
