"use client";

import { use, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ArrowLeft, RefreshCw } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { AccountStatusBadge } from "@/components/accounts/status-badge";
import { StepUpModal } from "@/components/step-up/step-up-modal";
import { PageContainer, PageError, PageLoading } from "@/components/layout/page-container";
import { useStepUp } from "@/hooks/use-step-up";
import { useLinkedAccountDetail, useRenewConsent, useRetrySync, useUnlinkAccount } from "@/lib/api/hooks";
import { accountTypeLabel, daysUntil, formatDate, formatRelativeOrDate, institutionLabel } from "@/lib/format";
import { toast } from "sonner";

const SCOPE_LABEL: Record<string, string> = {
  BALANCE_ONLY: "Balance only",
  BALANCE_AND_TRANSACTIONS: "Balance + transaction history",
};

export default function LinkedAccountDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = use(params);
  const router = useRouter();
  const { data: account, isLoading, isError } = useLinkedAccountDetail(id);
  const retrySync = useRetrySync();
  const unlinkAccount = useUnlinkAccount();
  const renewConsent = useRenewConsent();
  const [unlinkOpen, setUnlinkOpen] = useState(false);
  const stepUp = useStepUp();

  if (isLoading) {
    return (
      <PageContainer>
        <PageLoading lines={1} />
      </PageContainer>
    );
  }

  if (isError || !account) {
    return (
      <PageContainer>
        <PageError title="Couldn't load this account" description="It may have been unlinked, or something went wrong." />
      </PageContainer>
    );
  }

  const consentGrantId = account.consentGrantId;
  const expiryDays = daysUntil(account.consentExpiresAt);
  const showExpiryBanner = account.consentStatus === "ACTIVE" && expiryDays <= 30;

  async function handleUnlink() {
    try {
      const stepUpToken = await stepUp.requestStepUp("UNLINK_ACCOUNT");
      await unlinkAccount.mutateAsync({ accountId: id, stepUpToken });
      toast.success("Account unlinked. Historical data is kept until you request full deletion.");
      router.push("/accounts");
    } catch {
      // step-up cancelled or failed — action never started
    }
  }

  async function handleRenew() {
    try {
      const stepUpToken = await stepUp.requestStepUp("RENEW_CONSENT");
      await renewConsent.mutateAsync({ consentId: consentGrantId, consentDurationMonths: 12, stepUpToken });
      toast.success("Consent renewal started — continue at your bank to confirm.");
    } catch {
      // step-up cancelled or failed — action never started
    }
  }

  async function handleRetry() {
    await retrySync.mutateAsync(id);
    toast.success("Retry triggered.");
  }

  return (
    <PageContainer>
      <Link href="/accounts" className="mb-4 flex items-center gap-1 text-sm text-muted-foreground transition-colors hover:text-foreground">
        <ArrowLeft className="size-4" /> Linked accounts
      </Link>

      <div className="flex items-center gap-3">
        <h1 className="text-2xl font-bold tracking-tight text-foreground">{institutionLabel(account.institutionId)}</h1>
        <AccountStatusBadge status={account.status} />
      </div>
      <p className="text-sm text-muted-foreground">
        {accountTypeLabel(account.accountType)} •••• {account.maskedAccountNumber.slice(-4)}
      </p>

      {showExpiryBanner && (
        <Alert className="mt-4">
          <AlertTitle>Consent expires in {Math.max(expiryDays, 0)} days</AlertTitle>
          <AlertDescription>Renew now to keep syncing without interruption.</AlertDescription>
        </Alert>
      )}

      {account.status === "SYNC_FAILED" && (
        <Alert variant="destructive" className="mt-4">
          <AlertTitle>We couldn&apos;t complete syncing for this account</AlertTitle>
          <AlertDescription className="flex items-center justify-between gap-4">
            <span>Please try again.</span>
            <Button size="sm" variant="outline" onClick={handleRetry} disabled={retrySync.isPending}>
              <RefreshCw className="size-3.5" /> Retry
            </Button>
          </AlertDescription>
        </Alert>
      )}

      {account.status === "EXPIRED" && (
        <Alert variant="destructive" className="mt-4">
          <AlertTitle>Expired — reconnect to resume syncing</AlertTitle>
          <AlertDescription>Historical data already pulled has been kept.</AlertDescription>
        </Alert>
      )}

      {account.status === "TEMPORARILY_UNAVAILABLE" && (
        <Alert className="mt-4">
          <AlertTitle>Temporarily unavailable</AlertTitle>
          <AlertDescription>Your bank was temporarily removed from the supported network.</AlertDescription>
        </Alert>
      )}

      {account.status === "UNLINKED" && (
        <Alert className="mt-4">
          <AlertTitle>This account is unlinked</AlertTitle>
          <AlertDescription>
            Syncing stopped and consent was revoked. Historical data already pulled is kept unless you separately
            request full data deletion in Settings. Link the account again from Linked Accounts if you want to
            resume syncing.
          </AlertDescription>
        </Alert>
      )}

      <Card className="mt-6">
        <CardContent className="space-y-4">
          <DetailRow label="Data shared" value={SCOPE_LABEL[account.consentScope]} />
          <DetailRow label="Look-back period" value={`Last ${account.lookbackPeriodMonths} months`} />
          <DetailRow label="Last synced" value={formatRelativeOrDate(account.lastSyncedAt)} />
          <DetailRow label="Linked on" value={formatDate(account.linkedAt)} />
          <Separator />
          <DetailRow label="Consent status" value={account.consentStatus} />
          <DetailRow label="Consent expires" value={formatDate(account.consentExpiresAt)} />
        </CardContent>
      </Card>

      {account.status !== "UNLINKED" && (
        <>
          <div className="mt-6 flex gap-3">
            <Button onClick={handleRenew} disabled={!account.renewalAvailable || renewConsent.isPending}>
              Renew consent
            </Button>
            <Button variant="outline" onClick={() => setUnlinkOpen(true)}>
              Unlink
            </Button>
          </div>
          {!account.renewalAvailable && (
            <p className="mt-2 text-xs text-muted-foreground">
              Renewal opens 30 days before your consent expires.
            </p>
          )}
        </>
      )}

      {account.status === "UNLINKED" && (
        <Link href="/accounts/link" className="mt-6 inline-block">
          <Button>Link this account again</Button>
        </Link>
      )}

      <ConfirmDialog
        open={unlinkOpen}
        onOpenChange={setUnlinkOpen}
        title={`Unlink ${institutionLabel(account.institutionId)}?`}
        description="This stops future syncing immediately. Historical data already pulled is kept unless you separately request full data deletion in Settings."
        confirmLabel="Unlink account"
        onConfirm={handleUnlink}
        confirming={unlinkAccount.isPending}
      />

      <StepUpModal
        challenge={stepUp.challenge}
        error={stepUp.error}
        verifying={stepUp.verifying}
        onSubmit={stepUp.submit}
        onCancel={stepUp.cancel}
      />
    </PageContainer>
  );
}

function DetailRow({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex items-center justify-between text-sm">
      <span className="text-muted-foreground">{label}</span>
      <span className="font-medium">{value}</span>
    </div>
  );
}
