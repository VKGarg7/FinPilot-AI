package com.finpilot.backend.stepupauth.dto;

import jakarta.validation.constraints.NotBlank;

public record VerifyStepUpRequest(@NotBlank String response) {
}
