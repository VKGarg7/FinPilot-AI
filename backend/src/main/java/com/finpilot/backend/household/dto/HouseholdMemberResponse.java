package com.finpilot.backend.household.dto;

import com.finpilot.backend.household.domain.DataCategory;
import com.finpilot.backend.household.domain.HouseholdMember;
import com.finpilot.backend.household.domain.HouseholdMemberStatus;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record HouseholdMemberResponse(
        UUID id,
        UUID userId,
        HouseholdMemberStatus status,
        Instant joinedAt,
        Map<DataCategory, Boolean> sharingScope) {

    public static HouseholdMemberResponse from(HouseholdMember member, Map<DataCategory, Boolean> sharingScope) {
        return new HouseholdMemberResponse(member.getId(), member.getUserId(), member.getStatus(),
                member.getJoinedAt(), sharingScope);
    }
}
