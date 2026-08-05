"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useLinkFlowStore } from "@/lib/stores/link-flow-store";
import { ResultStep } from "@/components/accounts/link-flow/result-step";
import { PageContainer } from "@/components/layout/page-container";

export default function ResultPage() {
  const router = useRouter();
  const consentId = useLinkFlowStore((s) => s.consentId);

  useEffect(() => {
    if (!consentId) router.replace("/accounts/link");
  }, [consentId, router]);

  if (!consentId) return null;

  return (
    <PageContainer>
      <ResultStep />
    </PageContainer>
  );
}
