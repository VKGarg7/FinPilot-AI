package com.finpilot.backend.household.service;

import com.finpilot.backend.household.domain.DataCategory;
import com.finpilot.backend.household.domain.HouseholdMember;
import com.finpilot.backend.household.domain.SharingConsent;
import com.finpilot.backend.household.notification.HouseholdNotifier;
import com.finpilot.backend.household.repository.SharingConsentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Owns each member's per-category sharing scope. Sharing a category never implies
 * another (permission rule), and a scope change either fully succeeds or is fully
 * rolled back by {@code @Transactional} — never left half-applied (error-case rule).
 */
@Service
public class HouseholdConsentService {

    private final HouseholdMemberLookup memberLookup;
    private final SharingConsentRepository consentRepository;
    private final HouseholdNotifier notifier;

    public HouseholdConsentService(HouseholdMemberLookup memberLookup,
                                    SharingConsentRepository consentRepository, HouseholdNotifier notifier) {
        this.memberLookup = memberLookup;
        this.consentRepository = consentRepository;
        this.notifier = notifier;
    }

    /**
     * Overwrites the caller's full scope in one transaction: every category not
     * present in {@code grants} is treated as revoked, so the caller always submits
     * the complete desired state rather than a partial diff.
     */
    @Transactional
    public HouseholdMember reviseScope(UUID householdId, UUID userId, Map<DataCategory, Boolean> grants, Instant now) {
        HouseholdMember member = memberLookup.requireActiveMember(householdId, userId);
        for (DataCategory category : DataCategory.values()) {
            boolean granted = grants.getOrDefault(category, false);
            SharingConsent consent = consentRepository
                    .findByHouseholdMemberIdAndCategory(member.getId(), category)
                    .orElseGet(() -> new SharingConsent(UUID.randomUUID(), member.getId(), category, false, now));
            consent.revise(granted, now);
            consentRepository.save(consent);
        }
        notifier.notifyScopeChanged(userId, householdId);
        return member;
    }

    public Map<DataCategory, Boolean> getScope(UUID householdMemberId) {
        Map<DataCategory, Boolean> scope = new EnumMap<>(DataCategory.class);
        for (DataCategory category : DataCategory.values()) {
            scope.put(category, false);
        }
        for (SharingConsent consent : consentRepository.findByHouseholdMemberId(householdMemberId)) {
            scope.put(consent.getCategory(), consent.isGranted());
        }
        return scope;
    }

    public List<SharingConsent> listConsents(UUID householdMemberId) {
        return consentRepository.findByHouseholdMemberId(householdMemberId);
    }
}
