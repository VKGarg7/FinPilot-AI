package com.finpilot.backend.persona.dto;

import com.finpilot.backend.persona.domain.Persona;
import com.finpilot.backend.persona.domain.PersonaSetStatus;
import com.finpilot.backend.persona.domain.PersonaSource;
import com.finpilot.backend.persona.domain.UserProfile;

import java.time.Instant;

public record UserProfileResponse(
        Persona persona,
        PersonaSource personaSource,
        PersonaSetStatus personaSetStatus,
        Instant personaConfirmedAt,
        Instant nextReevaluationDueAt,
        boolean reevaluationPromptDue
) {
    public static UserProfileResponse from(UserProfile profile, Instant now) {
        return new UserProfileResponse(profile.getPersona(), profile.getPersonaSource(),
                profile.getPersonaSetStatus(), profile.getPersonaConfirmedAt(), profile.getNextReevaluationDueAt(),
                profile.shouldShowReevaluationPrompt(now));
    }
}
