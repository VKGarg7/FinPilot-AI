package com.finpilot.backend.household.service;

import com.finpilot.backend.household.domain.Household;
import com.finpilot.backend.household.domain.HouseholdMember;
import com.finpilot.backend.household.exception.HouseholdNotFoundException;
import com.finpilot.backend.household.notification.HouseholdNotifier;
import com.finpilot.backend.household.repository.HouseholdMemberRepository;
import com.finpilot.backend.household.repository.HouseholdRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Listing membership and leaving. Leaving is always available with no restriction and
 * takes effect immediately — the member's historical individual data is unaffected;
 * only their future contribution to shared views stops.
 */
@Service
public class HouseholdMembershipService {

    private final HouseholdRepository householdRepository;
    private final HouseholdMemberRepository memberRepository;
    private final HouseholdMemberLookup memberLookup;
    private final HouseholdNotifier notifier;

    public HouseholdMembershipService(HouseholdRepository householdRepository,
                                       HouseholdMemberRepository memberRepository, HouseholdMemberLookup memberLookup,
                                       HouseholdNotifier notifier) {
        this.householdRepository = householdRepository;
        this.memberRepository = memberRepository;
        this.memberLookup = memberLookup;
        this.notifier = notifier;
    }

    public Household getHousehold(UUID householdId) {
        return householdRepository.findById(householdId)
                .orElseThrow(() -> new HouseholdNotFoundException("Household not found: " + householdId));
    }

    public List<HouseholdMember> listMembers(UUID householdId) {
        return memberRepository.findByHouseholdId(householdId);
    }

    public java.util.Optional<HouseholdMember> findActiveMembership(UUID userId) {
        List<HouseholdMember> memberships = memberRepository.findByUserIdAndStatusOrderByJoinedAtAsc(userId,
                com.finpilot.backend.household.domain.HouseholdMemberStatus.ACTIVE);
        return memberships.stream().findFirst();
    }

    @Transactional
    public void leave(UUID householdId, UUID userId, Instant now) {
        HouseholdMember member = memberLookup.requireMember(householdId, userId);
        member.leave(now);
        memberRepository.save(member);
        notifier.notifyMemberLeft(householdId, userId);
    }
}
