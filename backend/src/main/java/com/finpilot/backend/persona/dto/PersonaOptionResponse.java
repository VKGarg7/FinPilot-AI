package com.finpilot.backend.persona.dto;

import com.finpilot.backend.persona.catalog.PersonaDefinition;
import com.finpilot.backend.persona.domain.Persona;

public record PersonaOptionResponse(Persona persona, String label, String description) {

    public static PersonaOptionResponse from(PersonaDefinition definition) {
        return new PersonaOptionResponse(definition.persona(), definition.label(), definition.description());
    }
}
