"use client";

import { motion } from "framer-motion";
import { TrendingUp, Wallet, Users, ShieldCheck } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import type { HouseholdMember, WidgetAttribution } from "@/lib/api/household-types";

function memberLabel(userId: string, members: HouseholdMember[], currentUserId: string): string {
  if (userId === currentUserId) return "You";
  const index = members.filter((m) => m.userId !== currentUserId).findIndex((m) => m.userId === userId);
  return index === 0 ? "Partner" : `Member ${index + 1}`;
}

export function HouseholdDashboardWidget({
  title,
  value,
  attribution,
  members,
  currentUserId,
}: {
  title: string;
  value: string;
  attribution: WidgetAttribution;
  members: HouseholdMember[];
  currentUserId: string;
}) {
  const contributing = attribution.contributingUserIds.map((id) => memberLabel(id, members, currentUserId));
  const nonSharing = attribution.nonSharingUserIds.map((id) => memberLabel(id, members, currentUserId));
  const isNetWorth = title.toLowerCase().includes("net worth");
  const Icon = isNetWorth ? TrendingUp : Wallet;

  return (
    <motion.div
      whileHover={{ y: -3 }}
      transition={{ type: "spring", stiffness: 300, damping: 20 }}
    >
      <Card className="group relative overflow-hidden transition-all duration-300 hover:shadow-lift">
        {/* Decorative gradient blob */}
        <div className="absolute -right-8 -top-8 size-24 rounded-full bg-gradient-to-br from-primary/10 to-secondary/10 blur-2xl transition-opacity duration-300 group-hover:opacity-100 opacity-60" />

        <CardHeader className="pb-2">
          <CardTitle className="flex items-center gap-2 text-sm text-muted-foreground">
            <div className="flex size-7 items-center justify-center rounded-lg bg-gradient-to-br from-primary/15 to-secondary/15">
              <Icon className="size-3.5 text-primary" />
            </div>
            {title}
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="text-3xl font-bold tabular-nums tracking-tight text-foreground">{value}</div>
          <div className="mt-3 space-y-1.5">
            {contributing.length > 0 ? (
              <p className="flex items-center gap-1.5 text-xs text-muted-foreground">
                <Users className="size-3 text-secondary" />
                <span>
                  Includes: <span className="font-medium text-foreground">{contributing.join(" + ")}</span>
                </span>
              </p>
            ) : (
              <p className="flex items-center gap-1.5 text-xs text-muted-foreground">
                <ShieldCheck className="size-3 text-warning" />
                No one has shared this category yet
              </p>
            )}
            {nonSharing.length > 0 && (
              <p className="text-xs text-muted-foreground/80">
                {nonSharing.join(", ")} {nonSharing.length === 1 ? "has" : "have"} not shared this category.
              </p>
            )}
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}