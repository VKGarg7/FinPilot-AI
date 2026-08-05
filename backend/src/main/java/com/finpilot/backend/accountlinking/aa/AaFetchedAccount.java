package com.finpilot.backend.accountlinking.aa;

import com.finpilot.backend.accountlinking.domain.AccountType;

/**
 * A single account discovered under a fulfilled AA consent, as returned by the
 * initial data pull. {@code accountFingerprint} is a stable, non-reversible
 * identifier derived from the account number — never the raw account number.
 */
public record AaFetchedAccount(String accountFingerprint, String maskedAccountNumber, AccountType accountType,
                                boolean balanceAvailable) {
}
