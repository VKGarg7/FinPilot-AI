package com.finpilot.backend.stepupauth.notification;

import com.finpilot.backend.stepupauth.domain.SensitiveAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Placeholder notifier that logs the notification events this module triggers.
 * Replace with a real client (email + in-app) for NOTIF-001 once that system exists.
 */
@Component
public class LoggingStepUpAuthNotifier implements StepUpAuthNotifier {

    private static final Logger log = LoggerFactory.getLogger(LoggingStepUpAuthNotifier.class);

    @Override
    public void notifySensitiveActionCompleted(UUID userId, SensitiveAction action) {
        log.info("NOTIFY user={} event=SENSITIVE_ACTION_COMPLETED action={}", userId, action);
    }

    @Override
    public void notifyStepUpChallengeLocked(UUID userId, SensitiveAction action) {
        log.info("NOTIFY user={} event=STEP_UP_CHALLENGE_LOCKED action={}", userId, action);
    }
}
