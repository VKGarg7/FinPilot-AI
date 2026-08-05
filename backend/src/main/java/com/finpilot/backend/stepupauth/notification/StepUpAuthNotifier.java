package com.finpilot.backend.stepupauth.notification;

import com.finpilot.backend.stepupauth.domain.SensitiveAction;

import java.util.UUID;

/**
 * Boundary to the shared notification system (NOTIF-001). Fires the out-of-app
 * security notification required after any successfully completed sensitive action
 * ("Your account was just unlinked - if this wasn't you, contact support
 * immediately"), independent of and secondary to the step-up check itself.
 */
public interface StepUpAuthNotifier {

    void notifySensitiveActionCompleted(UUID userId, SensitiveAction action);

    void notifyStepUpChallengeLocked(UUID userId, SensitiveAction action);
}
