package com.finpilot.backend.stepupauth.dto;

import com.finpilot.backend.stepupauth.domain.SensitiveAction;
import com.finpilot.backend.stepupauth.domain.StepUpMethod;
import jakarta.validation.constraints.NotNull;

public record InitiateStepUpRequest(
        @NotNull SensitiveAction action,
        @NotNull StepUpMethod method) {
}
