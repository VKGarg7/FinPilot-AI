package com.finpilot.backend.household.dto;

import jakarta.validation.constraints.NotBlank;

public record InviteHouseholdMemberRequest(@NotBlank String contact) {
}
