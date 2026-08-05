package com.finpilot.backend.household.repository;

import com.finpilot.backend.household.domain.DataCategory;
import com.finpilot.backend.household.domain.SharingConsent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SharingConsentRepository extends JpaRepository<SharingConsent, UUID> {

    List<SharingConsent> findByHouseholdMemberId(UUID householdMemberId);

    Optional<SharingConsent> findByHouseholdMemberIdAndCategory(UUID householdMemberId, DataCategory category);
}
