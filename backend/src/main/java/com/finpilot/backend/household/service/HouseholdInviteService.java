package com.finpilot.backend.household.service;

import com.finpilot.backend.household.domain.Household;
import com.finpilot.backend.household.domain.HouseholdInvite;
import com.finpilot.backend.household.domain.HouseholdMember;
import com.finpilot.backend.household.exception.HouseholdInviteExpiredException;
import com.finpilot.backend.household.exception.HouseholdInviteNotFoundException;
import com.finpilot.backend.household.exception.HouseholdInviteNotResolvableException;
import com.finpilot.backend.household.exception.HouseholdNotFoundException;
import com.finpilot.backend.household.identity.UserDirectory;
import com.finpilot.backend.household.notification.HouseholdNotifier;
import com.finpilot.backend.household.repository.HouseholdInviteRepository;
import com.finpilot.backend.household.repository.HouseholdMemberRepository;
import com.finpilot.backend.household.repository.HouseholdRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Implements the invite side of the ticket's business flow: an invite requires the
 * recipient's own separate acceptance to create membership, and never by itself grants
 * any data visibility (that's SharingConsent's job, entirely). Accepting only ever
 * creates a HouseholdMember row with no consents yet granted.
 */
@Service
public class HouseholdInviteService {

    static final Duration INVITE_VALIDITY = Duration.ofDays(7);
    static final Duration REMINDER_AFTER = Duration.ofDays(3);

    private final HouseholdRepository householdRepository;
    private final HouseholdMemberRepository memberRepository;
    private final HouseholdMembershipService membershipService;
    private final HouseholdInviteRepository inviteRepository;
    private final UserDirectory userDirectory;
    private final HouseholdNotifier notifier;

    public HouseholdInviteService(HouseholdRepository householdRepository, HouseholdMemberRepository memberRepository,
                                   HouseholdMembershipService membershipService, HouseholdInviteRepository inviteRepository,
                                   UserDirectory userDirectory, HouseholdNotifier notifier) {
        this.householdRepository = householdRepository;
        this.memberRepository = memberRepository;
        this.membershipService = membershipService;
        this.inviteRepository = inviteRepository;
        this.userDirectory = userDirectory;
        this.notifier = notifier;
    }
    @Transactional
    public HouseholdInvite invite(UUID inviterUserId, String invitedContact, Instant now) {
        if (!userDirectory.isValidContact(invitedContact)) {
            throw new HouseholdInviteNotResolvableException(
                    "Invite must be a valid email or phone number: " + invitedContact);
        }

        Household household = membershipService.findActiveMembership(inviterUserId)
                .map(m -> householdRepository.findById(m.getHouseholdId())
                        .orElseThrow(() -> new HouseholdNotFoundException("Household not found")))
                .orElseGet(() -> createHouseholdWithFounder(inviterUserId, now));

        HouseholdInvite invite = new HouseholdInvite(UUID.randomUUID(), household.getId(), inviterUserId,
                invitedContact, now, now.plus(INVITE_VALIDITY));
        inviteRepository.save(invite);
        notifier.notifyInviteReceived(invitedContact, household.getId(), invite.getId());
        return invite;
    }

    private Household createHouseholdWithFounder(UUID founderUserId, Instant now) {
        Household household = new Household(UUID.randomUUID(), "My Household", founderUserId, now);
        householdRepository.save(household);
        memberRepository.save(new HouseholdMember(UUID.randomUUID(), household.getId(), founderUserId, now));
        return household;
    }


    @Transactional
    public HouseholdMember accept(UUID inviteId, UUID acceptingUserId, Instant now) {
        HouseholdInvite invite = getInvite(inviteId);
        if (invite.isExpired(now)) {
            invite.expire(now);
            inviteRepository.save(invite);
            throw new HouseholdInviteExpiredException("This household invite has expired");
        }
        invite.accept(acceptingUserId, now);
        inviteRepository.save(invite);

        HouseholdMember member = new HouseholdMember(UUID.randomUUID(), invite.getHouseholdId(), acceptingUserId, now);
        memberRepository.save(member);
        return member;
    }

    @Transactional
    public void decline(UUID inviteId, Instant now) {
        HouseholdInvite invite = getInvite(inviteId);
        invite.decline(now);
        inviteRepository.save(invite);
    }

    public List<HouseholdInvite> listForHousehold(UUID householdId) {
        return inviteRepository.findByHouseholdId(householdId);
    }

    private HouseholdInvite getInvite(UUID inviteId) {
        return inviteRepository.findById(inviteId)
                .orElseThrow(() -> new HouseholdInviteNotFoundException("Household invite not found: " + inviteId));
    }

   
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void processExpiryAndReminders() {
        Instant now = Instant.now();
        for (HouseholdInvite invite : inviteRepository.findByStatus(
                com.finpilot.backend.household.domain.HouseholdInviteStatus.PENDING)) {
            if (invite.isExpired(now)) {
                invite.expire(now);
                inviteRepository.save(invite);
                notifier.notifyInviteNotAccepted(invite.getInvitedByUserId(), invite.getId());
            } else if (invite.canSendReminder(now) && now.isAfter(invite.getCreatedAt().plus(REMINDER_AFTER))) {
                invite.markReminderSent(now);
                inviteRepository.save(invite);
                notifier.notifyInviteReminder(invite.getInvitedContact(), invite.getId());
            }
        }
    }
}
