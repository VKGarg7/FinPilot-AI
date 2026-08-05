package com.finpilot.backend.household.dto;

import com.finpilot.backend.household.domain.HouseholdInvite;
import com.finpilot.backend.household.domain.HouseholdInviteStatus;

import java.time.Instant;
import java.util.UUID;

public record HouseholdInviteResponse(
        UUID id,
        UUID householdId,
        String invitedContact,
        HouseholdInviteStatus status,
        Instant expiresAt) {

    public static HouseholdInviteResponse from(HouseholdInvite invite) {
        return new HouseholdInviteResponse(invite.getId(), invite.getHouseholdId(), invite.getInvitedContact(),
                invite.getStatus(), invite.getExpiresAt());
    }
}
