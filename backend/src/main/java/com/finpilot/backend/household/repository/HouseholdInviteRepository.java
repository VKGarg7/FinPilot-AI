package com.finpilot.backend.household.repository;

import com.finpilot.backend.household.domain.HouseholdInvite;
import com.finpilot.backend.household.domain.HouseholdInviteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HouseholdInviteRepository extends JpaRepository<HouseholdInvite, UUID> {

    List<HouseholdInvite> findByHouseholdId(UUID householdId);

    Optional<HouseholdInvite> findByIdAndHouseholdId(UUID id, UUID householdId);

    List<HouseholdInvite> findByInvitedContactAndStatus(String invitedContact, HouseholdInviteStatus status);

    List<HouseholdInvite> findByStatus(HouseholdInviteStatus status);
}
