package com.finpilot.backend.household.service;

import com.finpilot.backend.household.domain.Dependent;
import com.finpilot.backend.household.domain.DependentEducationStage;
import com.finpilot.backend.household.repository.DependentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Manages linked, non-login dependent profiles (PROF-008) — a distinct concept from
 * adult HouseholdMembers. A dependent has no consent flow of its own; only the
 * guardian who added them can manage their data, since they cannot authenticate.
 */
@Service
public class DependentService {

    private final HouseholdMemberLookup memberLookup;
    private final DependentRepository dependentRepository;

    public DependentService(HouseholdMemberLookup memberLookup, DependentRepository dependentRepository) {
        this.memberLookup = memberLookup;
        this.dependentRepository = dependentRepository;
    }

    @Transactional
    public Dependent addDependent(UUID householdId, UUID guardianUserId, String name,
                                   DependentEducationStage educationStage, Instant now) {
        memberLookup.requireActiveMember(householdId, guardianUserId);
        Dependent dependent = new Dependent(UUID.randomUUID(), householdId, guardianUserId, name, educationStage, now);
        return dependentRepository.save(dependent);
    }

    public List<Dependent> listForHousehold(UUID householdId) {
        return dependentRepository.findByHouseholdId(householdId);
    }
}
