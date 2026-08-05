"use client";

import Link from "next/link";
import { Plus } from "lucide-react";
import { buttonVariants } from "@/components/ui/button";
import { AccountCard } from "@/components/accounts/account-card";
import { LinkedAccountsEmptyState } from "@/components/accounts/empty-state";
import { ReevaluationBanner } from "@/components/persona/reevaluation-banner";
import { PageContainer, PageError, PageLoading } from "@/components/layout/page-container";
import { useLinkedAccounts } from "@/lib/api/hooks";

export default function LinkedAccountsPage() {
  const { data: accounts, isLoading, isError } = useLinkedAccounts();

  return (
    <PageContainer>
      <ReevaluationBanner />
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-foreground">Linked accounts</h1>
          <p className="text-sm text-muted-foreground">Manage the bank accounts connected to FinPilot AI.</p>
        </div>
        {accounts && accounts.length > 0 && (
          <Link href="/accounts/link" className={buttonVariants({ size: "sm" })}>
            <Plus /> Add account
          </Link>
        )}
      </div>

      {isLoading && <PageLoading />}

      {isError && <PageError title="Couldn't load your linked accounts" description="Check your connection and try again." />}

      {accounts && accounts.length === 0 && <LinkedAccountsEmptyState />}

      {accounts && accounts.length > 0 && (
        <div className="space-y-3">
          {accounts.map((account) => (
            <AccountCard key={account.id} account={account} />
          ))}
        </div>
      )}
    </PageContainer>
  );
}
