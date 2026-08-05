package com.finpilot.backend.household.repository;

import com.finpilot.backend.household.domain.HouseholdMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HouseholdMemberRepository extends JpaRepository<HouseholdMember, UUID> {

    List<HouseholdMember> findByHouseholdId(UUID householdId);


    List<HouseholdMember> findByHouseholdIdAndUserIdOrderByJoinedAtAsc(UUID householdId, UUID userId);


    List<HouseholdMember> findByUserIdAndStatusOrderByJoinedAtAsc(UUID userId,
                                                                   com.finpilot.backend.household.domain.HouseholdMemberStatus status);
}
