package com.finpilot.backend.persona.dto;

import com.finpilot.backend.persona.domain.Persona;

/** persona == null means "Not sure / Skip for now" - maps to the safe GENERIC default. */
public record SelectPersonaRequest(Persona persona, boolean skip) {
}
