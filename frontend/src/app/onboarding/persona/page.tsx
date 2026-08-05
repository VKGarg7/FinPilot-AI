"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { motion } from "framer-motion";
import { ArrowRight, Sparkles } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { PersonaCard } from "@/components/persona/persona-card";
import { DashboardPreviewPanel, WhyItMattersPanel } from "@/components/persona/dashboard-preview-panel";
import { PageContainer } from "@/components/layout/page-container";
import { usePersonaOptions, useSelectPersona } from "@/lib/api/persona-hooks";
import type { Persona } from "@/lib/api/persona-types";
import { toast } from "sonner";

/**
 * Onboarding persona-selection step (Ticket 1.2 / PROF-007). Single-select, required
 * before continuing - "Not sure / Skip for now" maps to the safe GENERIC default rather
 * than blocking progress, per the ticket's validation rules.
 */
export default function PersonaSelectionPage() {
  const router = useRouter();
  const { data: options, isLoading, isError } = usePersonaOptions();
  const selectPersona = useSelectPersona();
  const [selected, setSelected] = useState<Persona | null>(null);

  async function handleContinue() {
    if (!selected) return;
    try {
      await selectPersona.mutateAsync({ persona: selected, skip: false });
      router.push("/accounts/link");
    } catch {
      toast.error("Couldn't save your selection. Please try again.");
    }
  }

  async function handleSkip() {
    try {
      await selectPersona.mutateAsync({ persona: null, skip: true });
      router.push("/accounts/link");
    } catch {
      toast.error("Couldn't continue. Please try again.");
    }
  }

  const selectedOption = options?.find((o) => o.persona === selected) ?? null;

  return (
    <PageContainer wide>
      <div className="grid w-full max-w-6xl gap-8 lg:grid-cols-[1fr_320px]">
        <div>
          <motion.div initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.5 }}>
            <span className="inline-flex items-center gap-1.5 rounded-full border border-primary/30 bg-primary/10 px-3 py-1 text-xs font-medium text-primary">
              <Sparkles className="size-3" /> Persona-Based Onboarding
            </span>

            <p className="mt-5 text-xs font-medium uppercase tracking-wide text-muted-foreground">Step 1 of 2</p>
            <h1 className="mt-1 text-2xl font-bold tracking-tight text-foreground">
              What best describes you right now?
            </h1>
            <p className="mt-1 text-sm text-muted-foreground">
              This helps us personalize your dashboard, insights and AI experience.
            </p>
          </motion.div>

          {isLoading && (
            <div className="mt-8 grid grid-cols-2 gap-3 sm:grid-cols-3">
              {Array.from({ length: 6 }).map((_, i) => (
                <Skeleton key={i} className="h-40 w-full rounded-2xl" />
              ))}
            </div>
          )}

          {isError && (
            <Alert variant="destructive" className="mt-8">
              <AlertTitle>Couldn&apos;t load personas</AlertTitle>
              <AlertDescription>Check your connection and try again.</AlertDescription>
            </Alert>
          )}

          {options && (
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              transition={{ duration: 0.5, delay: 0.1 }}
              className="mt-8 grid grid-cols-2 gap-3 sm:grid-cols-3"
            >
              {options.map((option) => (
                <PersonaCard
                  key={option.persona}
                  option={option}
                  selected={selected === option.persona}
                  onSelect={() => setSelected(option.persona)}
                />
              ))}
            </motion.div>
          )}

          <div className="mt-8 flex items-center justify-between">
            <button
              type="button"
              onClick={handleSkip}
              disabled={selectPersona.isPending}
              className="text-sm text-muted-foreground underline-offset-4 hover:text-foreground hover:underline"
            >
              You can change this anytime — Skip for now
            </button>
            <Button size="lg" onClick={handleContinue} disabled={!selected || selectPersona.isPending}>
              {selectPersona.isPending ? "Saving..." : "Continue"}
              <ArrowRight className="size-4" />
            </Button>
          </div>
        </div>

        <div className="hidden space-y-6 lg:block">
          <DashboardPreviewPanel option={selectedOption} />
          <WhyItMattersPanel />
        </div>
      </div>
    </PageContainer>
  );
}
