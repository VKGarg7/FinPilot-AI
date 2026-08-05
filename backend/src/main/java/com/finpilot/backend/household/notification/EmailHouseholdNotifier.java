package com.finpilot.backend.household.notification;

import com.finpilot.backend.common.mail.AsyncMailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Sends real emails for the invite-related events, where we actually have a delivery
 * address (the invitee's contact). The other notifications in this module only carry a
 * UUID user id — there's no user/email directory yet (AUTH-015 pending, see
 * household.identity.UserDirectory) — so those still fall back to a log line until
 * that lookup exists.
 *
 * <p>Delivery goes through {@link AsyncMailSender} so the caller's HTTP request
 * doesn't block on the SMTP handshake.
 */
@Component
public class EmailHouseholdNotifier implements HouseholdNotifier {

    private static final Logger log = LoggerFactory.getLogger(EmailHouseholdNotifier.class);

    private final AsyncMailSender mailSender;
    private final String fromAddress;
    private final String frontendBaseUrl;

    public EmailHouseholdNotifier(AsyncMailSender mailSender,
                                   @Value("${finpilot.mail.from}") String fromAddress,
                                   @Value("${finpilot.frontend-base-url}") String frontendBaseUrl) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @Override
    public void notifyInviteReceived(String invitedContact, UUID householdId, UUID inviteId) {
        if (!looksLikeEmail(invitedContact)) {
            log.info("NOTIFY contact={} event=HOUSEHOLD_INVITE_RECEIVED household={} invite={} (non-email contact, no SMS provider configured)",
                    invitedContact, householdId, inviteId);
            return;
        }
        String acceptUrl = frontendBaseUrl + "/household/invite/" + inviteId;
        mailSender.send(fromAddress, invitedContact, "You've been invited to a FinPilot AI household",
                "You've been invited to join a household on FinPilot AI so you can plan finances together.\n\n"
                        + "Joining only creates your membership — nothing of yours is shared until you separately "
                        + "choose what to share, category by category.\n\n"
                        + "Accept or decline the invite here:\n" + acceptUrl + "\n\n"
                        + "This invite expires in 7 days. If you weren't expecting this, you can ignore this email.");
    }

    @Override
    public void notifyInviteReminder(String invitedContact, UUID inviteId) {
        if (!looksLikeEmail(invitedContact)) {
            log.info("NOTIFY contact={} event=HOUSEHOLD_INVITE_REMINDER invite={}", invitedContact, inviteId);
            return;
        }
        String acceptUrl = frontendBaseUrl + "/household/invite/" + inviteId;
        mailSender.send(fromAddress, invitedContact, "Reminder: you have a pending FinPilot AI household invite",
                "Just a reminder — you still have an open household invite on FinPilot AI.\n\n"
                        + "Accept or decline here:\n" + acceptUrl + "\n\n"
                        + "This is the only reminder you'll get; the invite will simply expire if left unanswered.");
    }

    @Override
    public void notifyInviteNotAccepted(UUID inviterUserId, UUID inviteId) {
        log.info("NOTIFY user={} event=HOUSEHOLD_INVITE_NOT_ACCEPTED invite={}", inviterUserId, inviteId);
    }

    @Override
    public void notifyConsentGranted(UUID userId, UUID otherMemberUserId) {
        log.info("NOTIFY user={} event=HOUSEHOLD_CONSENT_GRANTED otherMember={}", userId, otherMemberUserId);
    }

    @Override
    public void notifyScopeChanged(UUID changedByUserId, UUID householdId) {
        log.info("NOTIFY user={} event=HOUSEHOLD_SCOPE_CHANGED household={}", changedByUserId, householdId);
    }

    @Override
    public void notifyMemberLeft(UUID householdId, UUID formerMemberUserId) {
        log.info("NOTIFY household={} event=HOUSEHOLD_MEMBER_LEFT formerMember={}", householdId, formerMemberUserId);
    }

    private static boolean looksLikeEmail(String contact) {
        return contact != null && contact.contains("@");
    }
}
