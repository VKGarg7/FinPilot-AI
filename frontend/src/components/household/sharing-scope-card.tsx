"use client";

import { useState } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { useReviseSharingScope } from "@/lib/api/household-hooks";
import type { DataCategory, SharingScope } from "@/lib/api/household-types";
import { toast } from "sonner";

const CATEGORY_LABEL: Record<DataCategory, string> = {
  NET_WORTH_SUMMARY: "Net worth summary",
  TRANSACTION_DETAIL: "Individual transaction detail",
  BUDGETS: "Budgets",
  GOALS: "Goals",
};

const CATEGORY_DESCRIPTION: Record<DataCategory, string> = {
  NET_WORTH_SUMMARY: "Your total net worth figure, not the accounts behind it.",
  TRANSACTION_DETAIL: "Line-item transactions — the most sensitive category.",
  BUDGETS: "Your category budgets and spend-to-date.",
  GOALS: "Your individual savings goals.",
};

const CATEGORIES: DataCategory[] = ["NET_WORTH_SUMMARY", "TRANSACTION_DETAIL", "BUDGETS", "GOALS"];

/**
 * The per-category consent screen the ticket requires: never a single all-or-nothing
 * toggle. Each category is its own explicit grant, and submitting always sends the
 * complete desired scope so a partial save can never leave an undefined state.
 */
export function SharingScopeCard({ householdId, scope }: { householdId: string; scope: SharingScope }) {
  const [draft, setDraft] = useState<SharingScope>(scope);
  const [dirty, setDirty] = useState(false);
  const reviseScope = useReviseSharingScope();

  function toggle(category: DataCategory) {
    setDraft((prev) => ({ ...prev, [category]: !prev[category] }));
    setDirty(true);
  }

  async function save() {
    try {
      await reviseScope.mutateAsync({ householdId, grants: draft });
      toast.success("Sharing preferences updated.");
      setDirty(false);
    } catch {
      toast.error("Couldn't save your sharing preferences — your previous scope is still in effect. Try again.");
      setDraft(scope);
    }
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>What you share with your household</CardTitle>
        <p className="text-sm text-muted-foreground">
          Each category is your own separate choice — sharing one never shares another.
        </p>
      </CardHeader>
      <CardContent className="space-y-1">
        {CATEGORIES.map((category) => (
          <button
            key={category}
            onClick={() => toggle(category)}
            className="flex w-full items-center justify-between border-t border-border py-3 text-left first:border-t-0"
          >
            <div>
              <div className="text-sm font-medium text-foreground">{CATEGORY_LABEL[category]}</div>
              <div className="text-xs text-muted-foreground">{CATEGORY_DESCRIPTION[category]}</div>
            </div>
            <div
              className={`flex h-6 w-11 shrink-0 items-center rounded-full transition-colors ${
                draft[category] ? "bg-primary" : "bg-muted"
              }`}
            >
              <div
                className={`size-5 rounded-full bg-white shadow transition-transform ${
                  draft[category] ? "translate-x-5" : "translate-x-0.5"
                }`}
              />
            </div>
          </button>
        ))}
        {dirty && (
          <div className="flex justify-end gap-2 pt-3">
            <Button variant="outline" onClick={() => { setDraft(scope); setDirty(false); }}>
              Cancel
            </Button>
            <Button onClick={save} disabled={reviseScope.isPending}>
              {reviseScope.isPending ? "Saving…" : "Save preferences"}
            </Button>
          </div>
        )}
      </CardContent>
    </Card>
  );
}
