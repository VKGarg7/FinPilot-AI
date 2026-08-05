"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useLinkFlowStore } from "@/lib/stores/link-flow-store";
import { ConsentStep } from "@/components/accounts/link-flow/consent-step";
import { PageContainer } from "@/components/layout/page-container";

export default function ConsentPage() {
  const router = useRouter();
  const selectedInstitution = useLinkFlowStore((s) => s.selectedInstitution);

  useEffect(() => {
    if (!selectedInstitution) router.replace("/accounts/link");
  }, [selectedInstitution, router]);

  if (!selectedInstitution) return null;

  return (
    <PageContainer>
      <ConsentStep />
    </PageContainer>
  );
}
