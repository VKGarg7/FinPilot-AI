package com.finpilot.backend.household.dto;

import com.finpilot.backend.household.domain.DependentEducationStage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddDependentRequest(@NotBlank String name, @NotNull DependentEducationStage educationStage) {
}
