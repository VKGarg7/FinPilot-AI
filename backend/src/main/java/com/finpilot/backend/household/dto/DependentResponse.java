package com.finpilot.backend.household.dto;

import com.finpilot.backend.household.domain.Dependent;
import com.finpilot.backend.household.domain.DependentEducationStage;

import java.util.UUID;

public record DependentResponse(UUID id, String name, DependentEducationStage educationStage) {

    public static DependentResponse from(Dependent dependent) {
        return new DependentResponse(dependent.getId(), dependent.getName(), dependent.getEducationStage());
    }
}
