package com.finpilot.backend.accountlinking.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Placeholder notifier that logs the notification events this module triggers.
 * Replace with a real client for NOTIF-001 once that system exists.
 */
@Component
public class LoggingAccountLinkingNotifier implements AccountLinkingNotifier {

    private static final Logger log = LoggerFactory.getLogger(LoggingAccountLinkingNotifier.class);

    @Override
    public void notifyAccountLinked(UUID userId, String institutionId) {
        log.info("NOTIFY user={} event=ACCOUNT_LINKED institution={}", userId, institutionId);
    }

    @Override
    public void notifySyncFailed(UUID userId, String institutionId) {
        log.info("NOTIFY user={} event=SYNC_FAILED institution={}", userId, institutionId);
    }

    @Override
    public void notifyConsentExpiringSoon(UUID userId, String institutionId, Instant expiresAt) {
        log.info("NOTIFY user={} event=CONSENT_EXPIRING_SOON institution={} expiresAt={}",
                userId, institutionId, expiresAt);
    }

    @Override
    public void notifyConsentExpired(UUID userId, String institutionId) {
        log.info("NOTIFY user={} event=CONSENT_EXPIRED institution={}", userId, institutionId);
    }
}
