"use client";

import { useState } from "react";
import Link from "next/link";
import { ArrowLeft, Sparkles } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { PersonaCard } from "@/components/persona/persona-card";
import { PageContainer } from "@/components/layout/page-container";
import { useChangePersona, usePersonaOptions, useUserProfile } from "@/lib/api/persona-hooks";
import type { Persona } from "@/lib/api/persona-types";
import { toast } from "sonner";

/**
 * Settings persona management (Ticket 1.2). Correcting an earlier wrong pick must be
 * trivially easy per the ticket's failure scenario - defaults update on next load, no
 * re-onboarding or logout/login required.
 */
export default function PersonaSettingsPage() {
  const { data: profile, isLoading: profileLoading } = useUserProfile({ enabled: true });
  const { data: options, isLoading: optionsLoading } = usePersonaOptions();
  const changePersona = useChangePersona();
  const [selected, setSelected] = useState<Persona | null>(null);

  const currentPersona = selected ?? profile?.persona ?? null;

  async function handleSave() {
    if (!selected || selected === profile?.persona) return;
    try {
      await changePersona.mutateAsync(selected);
      toast.success("Persona updated. Your dashboard and AI tone will reflect this now.");
    } catch {
      toast.error("Couldn't update persona. Please try again.");
    }
  }

  return (
    <PageContainer>
      <div className="w-full">
        <Link
          href="/accounts"
          className="mb-4 flex items-center gap-1 text-sm text-muted-foreground transition-colors hover:text-foreground"
        >
          <ArrowLeft className="size-4" /> Back
        </Link>

        <span className="inline-flex items-center gap-1.5 rounded-full border border-primary/30 bg-primary/10 px-3 py-1 text-xs font-medium text-primary">
          <Sparkles className="size-3" /> Change persona anytime
        </span>

        <h1 className="mt-5 text-2xl font-bold tracking-tight text-foreground">Your persona</h1>
        <p className="mt-1 text-sm text-muted-foreground">
          Picked the wrong one initially? Change it anytime — your dashboard and AI tone update immediately.
        </p>

        {(profileLoading || optionsLoading) && (
          <div className="mt-8 grid grid-cols-2 gap-3 sm:grid-cols-3">
            {Array.from({ length: 6 }).map((_, i) => (
              <Skeleton key={i} className="h-40 w-full rounded-2xl" />
            ))}
          </div>
        )}

        {options && (
          <div className="mt-8 grid grid-cols-2 gap-3 sm:grid-cols-3">
            {options.map((option) => (
              <PersonaCard
                key={option.persona}
                option={option}
                selected={currentPersona === option.persona}
                onSelect={() => setSelected(option.persona)}
              />
            ))}
          </div>
        )}

        {profile?.personaSetStatus === "NOT_YET_SET" && (
          <Alert className="mt-6">
            <AlertTitle>Persona not yet confirmed</AlertTitle>
            <AlertDescription>
              We couldn&apos;t save your original selection, so you&apos;re on the general default for now. Pick one
              above to personalize your experience.
            </AlertDescription>
          </Alert>
        )}

        <Button
          size="lg"
          className="mt-6"
          onClick={handleSave}
          disabled={!selected || selected === profile?.persona || changePersona.isPending}
        >
          {changePersona.isPending ? "Saving..." : "Save changes"}
        </Button>
      </div>
    </PageContainer>
  );
}
