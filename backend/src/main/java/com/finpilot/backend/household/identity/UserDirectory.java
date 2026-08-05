package com.finpilot.backend.household.identity;

import java.util.Optional;
import java.util.UUID;

/**
 * Boundary to platform identity/user-lookup, which doesn't exist yet in this codebase
 * (no User entity, no email/phone registry — AUTH-015 is still pending). An invite must
 * resolve to a valid recipient: either an existing account (looked up here) or a
 * syntactically valid email/phone for a new sign-up (validated here without a lookup).
 * Kept behind an interface, like AccountAggregatorClient, so the household module
 * doesn't couple to identity infrastructure that isn't built yet.
 */
public interface UserDirectory {

    Optional<UUID> findUserIdByContact(String contact);

    boolean isValidContact(String contact);
}
