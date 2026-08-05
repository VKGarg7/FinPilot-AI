"use client";

import Link from "next/link";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button, buttonVariants } from "@/components/ui/button";
import { useConfirmPersonaUnchanged, useDeferReevaluation, useUserProfile } from "@/lib/api/persona-hooks";
import { toast } from "sonner";

/**
 * "Still feels like you?" prompt (Ticket 1.2): non-intrusive in-app banner only, shown
 * at most once per interval. Dismissing without deciding just defers by the same
 * interval - no penalty, no push/email escalation for this particular prompt.
 */
export function ReevaluationBanner() {
  const { data: profile } = useUserProfile({ enabled: true });
  const confirmUnchanged = useConfirmPersonaUnchanged();
  const deferReevaluation = useDeferReevaluation();

  if (!profile?.reevaluationPromptDue) {
    return null;
  }

  async function handleConfirm() {
    await confirmUnchanged.mutateAsync();
    toast.success("Good to know — keeping your current setup.");
  }

  async function handleDefer() {
    await deferReevaluation.mutateAsync();
  }

  return (
    <Alert className="mb-6">
      <AlertTitle>Still feels like you?</AlertTitle>
      <AlertDescription className="flex flex-wrap items-center justify-between gap-3">
        <span>It&apos;s been a while since you set your persona — let us know if it still fits.</span>
        <span className="flex gap-2">
          <Button size="sm" variant="outline" onClick={handleDefer} disabled={deferReevaluation.isPending}>
            Not now
          </Button>
          <Button size="sm" variant="outline" onClick={handleConfirm} disabled={confirmUnchanged.isPending}>
            Yes, still accurate
          </Button>
          <Link href="/settings/persona" className={buttonVariants({ size: "sm" })}>
            Update it
          </Link>
        </span>
      </AlertDescription>
    </Alert>
  );
}
