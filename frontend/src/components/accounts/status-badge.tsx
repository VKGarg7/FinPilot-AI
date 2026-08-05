import { Badge } from "@/components/ui/badge";
import type { LinkedAccountStatus } from "@/lib/api/types";

const STATUS_CONFIG: Record<LinkedAccountStatus, { label: string; variant: "default" | "secondary" | "destructive" | "outline" | "warning" }> = {
  SYNCING: { label: "Syncing...", variant: "warning" },
  LINKED: { label: "Linked", variant: "default" },
  SYNC_FAILED: { label: "Sync failed", variant: "destructive" },
  EXPIRED: { label: "Expired", variant: "outline" },
  TEMPORARILY_UNAVAILABLE: { label: "Temporarily unavailable", variant: "outline" },
  UNLINKED: { label: "Unlinked", variant: "outline" },
};

export function AccountStatusBadge({ status }: { status: LinkedAccountStatus }) {
  const config = STATUS_CONFIG[status];
  return <Badge variant={config.variant}>{config.label}</Badge>;
}
