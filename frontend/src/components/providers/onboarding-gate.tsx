"use client";

import { useEffect } from "react";
import { usePathname, useRouter } from "next/navigation";
import { useUserProfile } from "@/lib/api/persona-hooks";
import { useLinkedAccounts } from "@/lib/api/hooks";

const EXEMPT_PREFIXES = ["/onboarding", "/accounts/link"];

/**
 * Mirrors the prototype's gated onboarding wizard (persona -> AA consent -> link
 * accounts, before the main app is reachable) using the real backend state instead
 * of local wizard state: unconfirmed persona or zero linked accounts routes back
 * into the relevant onboarding step.
 */
export function OnboardingGate() {
  const pathname = usePathname();
  const router = useRouter();
  const exempt = EXEMPT_PREFIXES.some((p) => pathname.startsWith(p));

  const { data: profile, isLoading: profileLoading } = useUserProfile({ enabled: !exempt });
  const { data: accounts, isLoading: accountsLoading } = useLinkedAccounts();

  useEffect(() => {
    if (exempt || profileLoading || accountsLoading) return;
    if (!profile || profile.personaSetStatus === "NOT_YET_SET") {
      router.replace("/onboarding/persona");
      return;
    }
    if (accounts && accounts.length === 0) {
      router.replace("/accounts/link");
    }
  }, [exempt, profile, profileLoading, accounts, accountsLoading, router]);

  return null;
}
