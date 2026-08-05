"use client";

import { motion } from "framer-motion";
import { Lock } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { useLinkFlowStore } from "@/lib/stores/link-flow-store";
import { useConsentCallback } from "@/lib/api/hooks";
import { ApiRequestError } from "@/lib/api/client";
import { toast } from "sonner";
import { useRouter } from "next/navigation";

/**
 * Stands in for the redirect to the bank's own secure authentication page. FinPilot AI
 * never sees or collects bank credentials here — this screen only simulates the user
 * returning from that external surface, either having completed authentication or
 * having backed out, matching the two outcomes in the ticket's detailed user flow.
 */
export function AuthenticatingStep() {
  const store = useLinkFlowStore();
  const consentCallback = useConsentCallback();
  const router = useRouter();

  async function handleReturn(authenticationCompleted: boolean) {
    if (!store.consentId) return;
    try {
      const result = await consentCallback.mutateAsync({ consentId: store.consentId, authenticationCompleted });
      store.setCallbackResult(result);
      router.push("/accounts/link/result");
    } catch (err) {
      if (err instanceof ApiRequestError && err.body?.error === "ACCOUNT_ALREADY_LINKED") {
        toast.info("This account is already linked.");
        const existingId = err.body.existingLinkedAccountId;
        store.reset();
        router.push(existingId ? `/accounts/${existingId}` : "/accounts");
        return;
      }
      toast.error("Something went wrong completing the sync. Please try again.");
      router.push("/accounts/link/result");
    }
  }

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.5 }}
      className="flex flex-col items-center py-10 text-center"
    >
      <div className="mb-6 flex size-20 items-center justify-center rounded-full bg-gradient-to-br from-primary/15 to-secondary/15">
        <motion.div
          animate={{ scale: [1, 1.06, 1] }}
          transition={{ duration: 2, repeat: Infinity, ease: "easeInOut" }}
          className="flex size-14 items-center justify-center rounded-full bg-card shadow-soft"
        >
          <Lock className="size-6 text-primary" />
        </motion.div>
      </div>
      <h1 className="text-xl font-bold tracking-tight text-foreground">Secure authentication</h1>
      <p className="mt-2 max-w-sm text-sm text-muted-foreground">
        You are being redirected to <span className="font-medium text-foreground">{store.selectedInstitution?.name ?? "your bank"}</span> to complete
        secure authentication.
      </p>
      <p className="mt-1 max-w-sm text-xs text-muted-foreground">
        FinPilot AI never sees or stores your bank login.
      </p>

      <Card className="mt-8 w-full max-w-sm">
        <CardContent className="space-y-3">
          <p className="text-xs font-medium uppercase tracking-wide text-muted-foreground">Demo controls</p>
          <Button className="w-full" size="lg" onClick={() => handleReturn(true)} disabled={consentCallback.isPending}>
            Simulate successful bank login
          </Button>
          <Button
            className="w-full"
            size="lg"
            variant="outline"
            onClick={() => handleReturn(false)}
            disabled={consentCallback.isPending}
          >
            Simulate backing out
          </Button>
        </CardContent>
      </Card>
    </motion.div>
  );
}
