"use client";

import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import type { StepUpChallenge } from "@/lib/api/step-up";

/**
 * The lightweight step-up modal required by AUTH-013: shown at the moment of a
 * sensitive action, states in plain language why it's appearing, and never lets the
 * gated action proceed without a fresh verification. Currently offers OTP entry (the
 * only method the backend issues); biometric/password fallback slots into `method`
 * once those client integrations exist.
 */
export function StepUpModal({
  challenge,
  error,
  verifying,
  onSubmit,
  onCancel,
}: {
  challenge: StepUpChallenge | null;
  error: string | null;
  verifying: boolean;
  onSubmit: (response: string) => void;
  onCancel: () => void;
}) {
  const [response, setResponse] = useState("");

  if (!challenge) return null;

  function handleSubmit() {
    onSubmit(response);
    setResponse("");
  }

  return (
    <Dialog open={!!challenge} onOpenChange={(open) => !open && onCancel()}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Verify it&apos;s you</DialogTitle>
          <DialogDescription>{challenge.promptMessage}</DialogDescription>
        </DialogHeader>

        <div className="space-y-2">
          <p className="text-xs text-muted-foreground">
            We sent a one-time code to your verified email. Enter it below to continue.
          </p>
          <Input
            autoFocus
            inputMode="numeric"
            placeholder="6-digit code"
            value={response}
            onChange={(e) => setResponse(e.target.value)}
            onKeyDown={(e) => e.key === "Enter" && handleSubmit()}
            disabled={verifying}
          />
          {error && <p className="text-xs text-destructive">{error}</p>}
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={onCancel} disabled={verifying}>
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={verifying || !response.trim()}>
            {verifying ? "Verifying…" : "Confirm"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
