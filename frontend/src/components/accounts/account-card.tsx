import Link from "next/link";
import { motion } from "framer-motion";
import { Building2, ChevronRight, RefreshCw } from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { AccountStatusBadge } from "@/components/accounts/status-badge";
import { accountTypeLabel, formatRelativeOrDate, institutionLabel } from "@/lib/format";
import type { LinkedAccount } from "@/lib/api/types";

export function AccountCard({ account }: { account: LinkedAccount }) {
  const isSyncing = account.status === "SYNCING";

  return (
    <motion.div
      whileHover={{ y: -4, scale: 1.01 }}
      transition={{ type: "spring", stiffness: 300, damping: 20 }}
    >
      <Link href={`/accounts/${account.id}`} className="block">
        <Card className="group relative overflow-hidden transition-all duration-300 hover:border-primary/40 hover:shadow-lift">
          {/* Decorative gradient accent */}
          <div className="absolute inset-y-0 left-0 w-1 bg-gradient-to-b from-primary via-secondary to-accent opacity-0 transition-opacity duration-300 group-hover:opacity-100" />

          <CardContent className="flex items-center gap-4 py-4">
            <div className="relative flex size-12 shrink-0 items-center justify-center rounded-2xl bg-gradient-to-br from-primary/15 to-secondary/15 transition-transform duration-300 group-hover:scale-110">
              <Building2 className="size-6 text-primary" />
              {isSyncing && (
                <span className="absolute -right-1 -top-1 flex size-3">
                  <span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-secondary opacity-75" />
                  <span className="relative inline-flex size-3 rounded-full bg-secondary" />
                </span>
              )}
            </div>
            <div className="min-w-0 flex-1">
              <div className="flex items-center gap-2">
                <p className="truncate font-semibold text-foreground">{institutionLabel(account.institutionId)}</p>
                <AccountStatusBadge status={account.status} />
              </div>
              <p className="mt-0.5 text-sm text-muted-foreground">
                {accountTypeLabel(account.accountType)} •••• {account.maskedAccountNumber.slice(-4)}
              </p>
              <p className="mt-0.5 flex items-center gap-1 text-xs text-muted-foreground">
                {isSyncing ? (
                  <>
                    <RefreshCw className="size-3 animate-spin text-secondary" />
                    Syncing your data...
                  </>
                ) : (
                  <>Last synced {formatRelativeOrDate(account.lastSyncedAt)}</>
                )}
              </p>
            </div>
            <ChevronRight className="size-4 shrink-0 text-muted-foreground transition-transform duration-300 group-hover:translate-x-1 group-hover:text-primary" />
          </CardContent>
        </Card>
      </Link>
    </motion.div>
  );
}