package com.finpilot.backend.persona.catalog;

import com.finpilot.backend.persona.domain.Persona;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Static persona-to-defaults mapping (PROF-007-01/02, DASH-010). Downstream Dashboard
 * (M04) and AI Assistant (M17) modules are expected to consume this as their source of
 * default configuration once built; this module only defines and serves it.
 */
@Component
public class PersonaCatalog {

    private final Map<Persona, PersonaDefinition> definitions;

    public PersonaCatalog() {
        List<PersonaDefinition> seed = List.of(
                new PersonaDefinition(
                        Persona.STUDENT, "Student",
                        "Learning to manage money for the first time — no dependents, limited income.",
                        List.of("spending_overview", "savings_streak", "goal_tracker"),
                        List.of("student_essentials"),
                        AiTone.FOUNDATIONAL_ENCOURAGING,
                        List.of("savings_habits", "budgeting_basics"),
                        List.of("tax_optimization", "retirement_planning")
                ),
                new PersonaDefinition(
                        Persona.WORKING_PROFESSIONAL, "Working Professional",
                        "Steady employer income — building savings, investments, and long-term goals.",
                        List.of("spending_overview", "budget_tracker", "investment_summary", "goal_tracker",
                                "net_worth"),
                        List.of("50_30_20", "aggressive_savings"),
                        AiTone.STANDARD,
                        List.of("tax_optimization", "investment_growth", "retirement_planning"),
                        List.of()
                ),
                new PersonaDefinition(
                        Persona.MANAGING_A_FAMILY, "Managing a Family",
                        "Household budgeting, dependents, and planning for shared and future expenses.",
                        List.of("household_budget", "spending_overview", "goal_tracker", "insurance_summary",
                                "net_worth"),
                        List.of("household_budget", "education_fund"),
                        AiTone.STANDARD,
                        List.of("insurance_coverage", "education_planning", "household_budgeting"),
                        List.of()
                ),
                new PersonaDefinition(
                        Persona.FREELANCER_GIG_WORKER, "Freelancer / Gig Worker",
                        "Irregular income, no employer benefits — I manage it all myself.",
                        List.of("income_smoothing", "spending_overview", "tax_provisioning", "savings_streak"),
                        List.of("variable_income_buffer"),
                        AiTone.FOUNDATIONAL_ENCOURAGING,
                        List.of("tax_provisioning", "income_variability", "emergency_fund"),
                        List.of()
                ),
                new PersonaDefinition(
                        Persona.BUSINESS_OWNER, "Business Owner",
                        "Running a business — tracking cash flow, taxes, and separating personal and business finances.",
                        List.of("cash_flow", "tax_provisioning", "net_worth", "investment_summary"),
                        List.of("business_personal_split"),
                        AiTone.TECHNICAL_TERSE,
                        List.of("tax_optimization", "cash_flow_management"),
                        List.of("savings_habits")
                ),
                new PersonaDefinition(
                        Persona.RETIRED, "Retired",
                        "Living off savings and pensions — focused on preserving and drawing down wealth safely.",
                        List.of("net_worth_drawdown", "insurance_summary", "income_streams"),
                        List.of("drawdown_plan"),
                        AiTone.SIMPLIFIED_LARGE_FONT,
                        List.of("net_worth_drawdown", "healthcare_insurance"),
                        List.of("tax_optimization", "aggressive_savings")
                ),
                new PersonaDefinition(
                        Persona.FINANCIAL_ADVISOR, "Financial Advisor",
                        "Managing finances professionally — I want detailed, technical views.",
                        List.of("net_worth", "investment_summary", "cash_flow", "tax_provisioning",
                                "goal_tracker"),
                        List.of("advanced_portfolio"),
                        AiTone.TECHNICAL_TERSE,
                        List.of("investment_growth", "tax_optimization"),
                        List.of()
                ),
                new PersonaDefinition(
                        Persona.GENERIC, "Not sure / Skip for now",
                        "A safe general-purpose default — you can pick a more specific persona anytime in Settings.",
                        List.of("spending_overview", "savings_streak", "goal_tracker"),
                        List.of("50_30_20"),
                        AiTone.STANDARD,
                        List.of(),
                        List.of()
                )
        );
        this.definitions = seed.stream().collect(Collectors.toMap(PersonaDefinition::persona, d -> d));
    }

    public List<PersonaDefinition> selectablePersonas() {
        return definitions.values().stream()
                .filter(d -> d.persona() != Persona.GENERIC)
                .toList();
    }

    public Optional<PersonaDefinition> find(Persona persona) {
        return Optional.ofNullable(definitions.get(persona));
    }

    public PersonaDefinition require(Persona persona) {
        return find(persona).orElseThrow(() -> new IllegalStateException("No definition for persona " + persona));
    }
}
