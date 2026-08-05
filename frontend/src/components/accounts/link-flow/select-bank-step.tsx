"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { motion } from "framer-motion";
import { Search, Landmark, ChevronRight } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { Badge } from "@/components/ui/badge";
import { useInstitutionSearch } from "@/lib/api/hooks";
import { useLinkFlowStore } from "@/lib/stores/link-flow-store";
import type { Institution } from "@/lib/api/types";

export function SelectBankStep() {
  const [query, setQuery] = useState("");
  const { data: institutions, isLoading } = useInstitutionSearch(query);
  const selectInstitution = useLinkFlowStore((s) => s.selectInstitution);
  const router = useRouter();

  function handleSelect(institution: Institution) {
    if (!institution.supported) return;
    selectInstitution(institution);
    router.push("/accounts/link/consent");
  }

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.5 }}
    >
      <h1 className="text-2xl font-bold tracking-tight text-foreground">Select your bank</h1>
      <p className="mt-1 text-sm text-muted-foreground">
        Search and select your bank from our supported institutions.
      </p>

      <div className="relative mt-6">
        <Search className="absolute left-4 top-1/2 size-4 -translate-y-1/2 text-muted-foreground" />
        <Input
          className="pl-11"
          placeholder="Search for your bank"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
      </div>

      <p className="mt-6 mb-2 text-xs font-medium uppercase tracking-wide text-muted-foreground">
        Popular banks
      </p>

      <div className="space-y-2">
        {isLoading && (
          <>
            <Skeleton className="h-16 w-full rounded-2xl" />
            <Skeleton className="h-16 w-full rounded-2xl" />
          </>
        )}

        {institutions?.map((institution, i) => (
          <motion.button
            key={institution.id}
            type="button"
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.3, delay: i * 0.03 }}
            whileHover={institution.supported ? { y: -3 } : undefined}
            disabled={!institution.supported}
            onClick={() => handleSelect(institution)}
            className={
              institution.supported
                ? "flex w-full items-center justify-between rounded-2xl border border-border bg-card px-4 py-4 text-left shadow-soft transition-colors hover:border-primary/40 hover:bg-hover"
                : "flex w-full items-center justify-between rounded-2xl border border-border bg-card px-4 py-4 text-left opacity-60"
            }
          >
            <div className="flex items-center gap-3">
              <div className="flex size-10 shrink-0 items-center justify-center rounded-full bg-muted">
                <Landmark className="size-5 text-primary" />
              </div>
              <span className="font-medium text-foreground">{institution.name}</span>
            </div>
            {institution.supported ? (
              <ChevronRight className="size-4 text-muted-foreground" />
            ) : (
              <Badge variant="outline">Not yet supported</Badge>
            )}
          </motion.button>
        ))}

        {institutions?.some((i) => !i.supported) && (
          <p className="pt-2 text-xs text-muted-foreground">
            Don&apos;t see your bank supported? Enter transactions manually or upload statements instead.
          </p>
        )}
      </div>
    </motion.div>
  );
}
