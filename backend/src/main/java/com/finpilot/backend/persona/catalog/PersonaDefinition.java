package com.finpilot.backend.persona.catalog;

import com.finpilot.backend.persona.domain.Persona;

import java.util.List;

/**
 * The product-level default configuration a persona drives: dashboard widget set,
 * budget template suggestions, AI tone, and which insight categories are emphasized
 * vs. deprioritized. Defaults only - never gates or hides a feature (see PersonaService).
 */
public record PersonaDefinition(
        Persona persona,
        String label,
        String description,
        List<String> defaultWidgets,
        List<String> defaultBudgetTemplates,
        AiTone aiTone,
        List<String> emphasizedInsightCategories,
        List<String> deprioritizedInsightCategories
) {
}
