import {
  GraduationCap,
  Briefcase,
  Users,
  Laptop,
  Building2,
  PalmtreeIcon,
  LineChart,
  type LucideIcon,
} from "lucide-react";
import type { Persona } from "@/lib/api/persona-types";

interface PersonaVisual {
  icon: LucideIcon;
  gradient: string;
}

export const PERSONA_VISUALS: Partial<Record<Persona, PersonaVisual>> = {
  STUDENT: {
    icon: GraduationCap,
    gradient: "from-accent to-accent/70",
  },
  WORKING_PROFESSIONAL: {
    icon: Briefcase,
    gradient: "from-primary to-primary/70",
  },
  MANAGING_A_FAMILY: {
    icon: Users,
    gradient: "from-destructive to-destructive/70",
  },
  FREELANCER_GIG_WORKER: {
    icon: Laptop,
    gradient: "from-warning to-warning/70",
  },
  BUSINESS_OWNER: {
    icon: Building2,
    gradient: "from-accent to-primary/70",
  },
  RETIRED: {
    icon: PalmtreeIcon,
    gradient: "from-secondary to-secondary/70",
  },
  FINANCIAL_ADVISOR: {
    icon: LineChart,
    gradient: "from-primary to-secondary/70",
  },
};

export const DEFAULT_PERSONA_VISUAL: PersonaVisual = {
  icon: Users,
  gradient: "from-muted-foreground to-muted-foreground/70",
};

export function personaVisual(persona: Persona): PersonaVisual {
  return PERSONA_VISUALS[persona] ?? DEFAULT_PERSONA_VISUAL;
}
