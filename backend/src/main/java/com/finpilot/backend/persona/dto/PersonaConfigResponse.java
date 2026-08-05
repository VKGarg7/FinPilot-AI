package com.finpilot.backend.persona.dto;

import com.finpilot.backend.persona.catalog.AiTone;
import com.finpilot.backend.persona.catalog.PersonaDefinition;
import com.finpilot.backend.persona.domain.Persona;

import java.util.List;

public record PersonaConfigResponse(
        Persona persona,
        String label,
        List<String> defaultWidgets,
        List<String> defaultBudgetTemplates,
        AiTone aiTone,
        List<String> emphasizedInsightCategories,
        List<String> deprioritizedInsightCategories
) {
    public static PersonaConfigResponse from(PersonaDefinition definition) {
        return new PersonaConfigResponse(definition.persona(), definition.label(), definition.defaultWidgets(),
                definition.defaultBudgetTemplates(), definition.aiTone(), definition.emphasizedInsightCategories(),
                definition.deprioritizedInsightCategories());
    }
}
