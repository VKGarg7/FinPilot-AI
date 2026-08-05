import Link from "next/link";
import { Landmark } from "lucide-react";
import { buttonVariants } from "@/components/ui/button";
import { EmptyState } from "@/components/layout/empty-state";

export function LinkedAccountsEmptyState() {
  return (
    <EmptyState
      icon={<Landmark className="size-8 text-primary" />}
      title="No accounts linked yet"
      description="Link an account to unlock automatic tracking and AI insights."
    >
      <Link href="/accounts/link" className={buttonVariants({ size: "lg" })}>
        Link your first account
      </Link>
    </EmptyState>
  );
}