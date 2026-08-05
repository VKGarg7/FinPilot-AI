package com.finpilot.backend.household.notification;

import java.util.UUID;

/**
 * Boundary to the shared notification system (NOTIF-001). Covers every notification
 * this module's business rules require: invite received, consent-granted confirmation
 * to both parties, a member changing scope or leaving (sent to remaining members
 * without detailing why, to preserve the leaving member's privacy), and the single
 * invite-not-accepted notice to the inviter.
 */
public interface HouseholdNotifier {

    void notifyInviteReceived(String invitedContact, UUID householdId, UUID inviteId);

    void notifyInviteReminder(String invitedContact, UUID inviteId);

    void notifyInviteNotAccepted(UUID inviterUserId, UUID inviteId);

    void notifyConsentGranted(UUID userId, UUID otherMemberUserId);

    void notifyScopeChanged(UUID changedByUserId, UUID householdId);

    void notifyMemberLeft(UUID householdId, UUID formerMemberUserId);
}
