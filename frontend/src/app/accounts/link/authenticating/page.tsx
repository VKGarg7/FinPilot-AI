"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useLinkFlowStore } from "@/lib/stores/link-flow-store";
import { AuthenticatingStep } from "@/components/accounts/link-flow/authenticating-step";
import { PageContainer } from "@/components/layout/page-container";

export default function AuthenticatingPage() {
  const router = useRouter();
  const consentId = useLinkFlowStore((s) => s.consentId);

  useEffect(() => {
    if (!consentId) router.replace("/accounts/link");
  }, [consentId, router]);

  if (!consentId) return null;

  return (
    <PageContainer>
      <AuthenticatingStep />
    </PageContainer>
  );
}
