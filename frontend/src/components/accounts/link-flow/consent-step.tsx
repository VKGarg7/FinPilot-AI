"use client";

import { useRouter } from "next/navigation";
import { motion } from "framer-motion";
import { ArrowLeft, ShieldCheck } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";
import { useLinkFlowStore } from "@/lib/stores/link-flow-store";
import { useInitiateConsent } from "@/lib/api/hooks";
import { toast } from "sonner";

const LOOKBACK_OPTIONS = [3, 6, 12, 24];
const DURATION_OPTIONS = [
  { months: 6, label: "6 months" },
  { months: 12, label: "1 year" },
  { months: 24, label: "2 years" },
];

export function ConsentStep() {
  const store = useLinkFlowStore();
  const { selectedInstitution, scope, lookbackPeriodMonths, consentDurationMonths } = store;
  const initiateConsent = useInitiateConsent();
  const router = useRouter();

  if (!selectedInstitution) return null;

  async function handleApprove() {
    try {
      const result = await initiateConsent.mutateAsync({
        institutionId: selectedInstitution!.id,
        scope,
        lookbackPeriodMonths,
        consentDurationMonths,
      });
      if (result.authenticationRedirectUrl) {
        store.beginAuthentication(result.consentId, result.authenticationRedirectUrl);
        router.push("/accounts/link/authenticating");
      }
    } catch {
      toast.error("Couldn't start the consent request. Please try again.");
    }
  }

  function handleBack() {
    store.reset();
    router.push("/accounts/link");
  }

  return (
    <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} transition={{ duration: 0.5 }}>
      <button
        onClick={handleBack}
        className="mb-4 flex items-center gap-1 text-sm text-muted-foreground transition-colors hover:text-foreground"
      >
        <ArrowLeft className="size-4" /> Choose a different bank
      </button>

      <div className="flex items-center gap-2">
        <div className="flex size-9 items-center justify-center rounded-full bg-secondary/15">
          <ShieldCheck className="size-4 text-secondary" />
        </div>
        <h1 className="text-2xl font-bold tracking-tight text-foreground">Review &amp; give consent</h1>
      </div>
      <p className="mt-2 text-sm text-muted-foreground">
        FinPilot AI uses this data to power your dashboard, budgets and AI insights. Connecting to{" "}
        <span className="font-medium text-foreground">{selectedInstitution.name}</span>. We never see or store your
        bank login.
      </p>

      <Card className="mt-6">
        <CardContent className="space-y-6">
          <section>
            <h2 className="text-sm font-medium text-foreground">Data to share</h2>
            <div className="mt-3 space-y-1">
              <ConsentToggle
                label="Balance only"
                description="View your account balance."
                selected={scope === "BALANCE_ONLY"}
                onSelect={() => store.setScope("BALANCE_ONLY")}
              />
              <ConsentToggle
                label="Balance + transactions"
                description="View transactions &amp; details, enables budgets and AI insights."
                selected={scope === "BALANCE_AND_TRANSACTIONS"}
                onSelect={() => store.setScope("BALANCE_AND_TRANSACTIONS")}
              />
            </div>
          </section>

          <Separator />

          <section>
            <h2 className="text-sm font-medium text-foreground">Look-back period</h2>
            <div className="mt-3 flex flex-wrap gap-2">
              {LOOKBACK_OPTIONS.map((months) => (
                <PillOption
                  key={months}
                  label={`Last ${months} months`}
                  selected={lookbackPeriodMonths === months}
                  onSelect={() => store.setLookbackPeriodMonths(months)}
                />
              ))}
            </div>
          </section>

          <Separator />

          <section>
            <h2 className="text-sm font-medium text-foreground">Consent duration</h2>
            <p className="text-xs text-muted-foreground">Renewable any time from 30 days before it expires.</p>
            <div className="mt-3 flex flex-wrap gap-2">
              {DURATION_OPTIONS.map((option) => (
                <PillOption
                  key={option.months}
                  label={option.label}
                  selected={consentDurationMonths === option.months}
                  onSelect={() => store.setConsentDurationMonths(option.months)}
                />
              ))}
            </div>
          </section>

          <Separator />

          <section>
            <h2 className="text-sm font-medium text-foreground">Purpose</h2>
            <p className="mt-1 text-sm text-muted-foreground">
              To power your dashboard, budgets, and AI insights.
            </p>
          </section>
        </CardContent>
      </Card>

      <Button
        className="mt-6 w-full"
        size="lg"
        onClick={handleApprove}
        disabled={initiateConsent.isPending}
      >
        {initiateConsent.isPending ? "Starting..." : "Continue"}
      </Button>
    </motion.div>
  );
}

function ConsentToggle({
  label,
  description,
  selected,
  onSelect,
}: {
  label: string;
  description: string;
  selected: boolean;
  onSelect: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onSelect}
      className="flex w-full items-center justify-between gap-4 rounded-xl px-2 py-2.5 text-left transition-colors hover:bg-hover"
    >
      <div>
        <p className="text-sm font-medium text-foreground">{label}</p>
        <p className="mt-0.5 text-xs text-muted-foreground">{description}</p>
      </div>
      <span
        role="switch"
        aria-checked={selected}
        className={`relative inline-flex h-6 w-11 shrink-0 items-center rounded-full transition-colors ${
          selected ? "bg-secondary" : "bg-border"
        }`}
      >
        <motion.span
          layout
          transition={{ type: "spring", stiffness: 500, damping: 30 }}
          className="inline-block size-4.5 rounded-full bg-white shadow"
          style={{ marginLeft: selected ? "22px" : "3px" }}
        />
      </span>
    </button>
  );
}

function PillOption({ label, selected, onSelect }: { label: string; selected: boolean; onSelect: () => void }) {
  return (
    <button
      type="button"
      onClick={onSelect}
      className={`rounded-full border px-4 py-2 text-sm font-medium transition-colors ${
        selected
          ? "border-primary bg-primary text-primary-foreground"
          : "border-border text-foreground hover:border-primary/40 hover:bg-hover"
      }`}
    >
      {label}
    </button>
  );
}
