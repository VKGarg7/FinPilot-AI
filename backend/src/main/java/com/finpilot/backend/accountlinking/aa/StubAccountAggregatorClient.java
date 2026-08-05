package com.finpilot.backend.accountlinking.aa;

import com.finpilot.backend.accountlinking.domain.AccountType;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Deterministic in-memory stand-in for the real Account Aggregator network client.
 * Simulates a successful redirect handoff and a successful initial account pull so the
 * rest of the linking flow can be developed and demoed end-to-end. Swap for a real AA
 * sandbox integration when that engineering work is scoped.
 */
@Component
public class StubAccountAggregatorClient implements AccountAggregatorClient {

    // Maps an AA consent handle back to the (user, institution) it was issued for, so a
    // fresh consent request for an account the user already linked still resolves to the
    // same account fingerprint - matching how a real bank account's identity is stable
    // across separate consent grants.
    private final Map<String, String> institutionByHandle = new ConcurrentHashMap<>();

    @Override
    public AaConsentInitiation initiateConsent(AaConsentRequest request) {
        String handle = "aa-consent-" + UUID.randomUUID();
        institutionByHandle.put(handle, request.userId() + ":" + request.institutionId());
        String redirectUrl = "https://sandbox-aa.example/authenticate?handle=" + handle
                + "&institution=" + request.institutionId();
        return new AaConsentInitiation(handle, redirectUrl);
    }

    @Override
    public List<AaFetchedAccount> fetchInitialAccounts(String aaConsentHandle) {
        boolean balanceAvailable = true;
        String accountKey = institutionByHandle.getOrDefault(aaConsentHandle, aaConsentHandle);
        String fingerprint = "fp-" + UUID.nameUUIDFromBytes(accountKey.getBytes(StandardCharsets.UTF_8));
        return List.of(new AaFetchedAccount(fingerprint, "XXXX1234", AccountType.SAVINGS, balanceAvailable));
    }

    @Override
    public void revokeConsent(String aaConsentHandle) {
        // No-op: stub has no external session to tear down.
    }
}
