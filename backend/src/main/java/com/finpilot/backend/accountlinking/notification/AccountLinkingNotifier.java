package com.finpilot.backend.accountlinking.notification;

import java.util.UUID;

/**
 * Boundary to the shared notification system (NOTIF-001). The account-linking module
 * only decides *when* a notification fires per the ticket's business rules; actual
 * delivery (in-app, push, email) is that system's concern.
 */
public interface AccountLinkingNotifier {

    void notifyAccountLinked(UUID userId, String institutionId);

    void notifySyncFailed(UUID userId, String institutionId);

    void notifyConsentExpiringSoon(UUID userId, String institutionId, java.time.Instant expiresAt);

    void notifyConsentExpired(UUID userId, String institutionId);
}
