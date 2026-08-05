export type Persona =
  | "STUDENT"
  | "WORKING_PROFESSIONAL"
  | "MANAGING_A_FAMILY"
  | "FREELANCER_GIG_WORKER"
  | "BUSINESS_OWNER"
  | "RETIRED"
  | "FINANCIAL_ADVISOR"
  | "GENERIC";

export type PersonaSource = "USER_SELECTED" | "SKIPPED_DEFAULT" | "SYSTEM_FALLBACK";

export type PersonaSetStatus = "CONFIRMED" | "NOT_YET_SET";

export type AiTone = "FOUNDATIONAL_ENCOURAGING" | "STANDARD" | "TECHNICAL_TERSE" | "SIMPLIFIED_LARGE_FONT";

export interface PersonaOption {
  persona: Persona;
  label: string;
  description: string;
}

export interface PersonaConfig {
  persona: Persona;
  label: string;
  defaultWidgets: string[];
  defaultBudgetTemplates: string[];
  aiTone: AiTone;
  emphasizedInsightCategories: string[];
  deprioritizedInsightCategories: string[];
}

export interface UserProfile {
  persona: Persona;
  personaSource: PersonaSource;
  personaSetStatus: PersonaSetStatus;
  personaConfirmedAt: string;
  nextReevaluationDueAt: string;
  reevaluationPromptDue: boolean;
}

export interface SelectPersonaRequest {
  persona: Persona | null;
  skip: boolean;
}
