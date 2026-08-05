"use client";

import { useState } from "react";
import { Plus, LogOut } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { HouseholdEmptyState } from "@/components/household/empty-state";
import { SharingScopeCard } from "@/components/household/sharing-scope-card";
import { HouseholdDashboardWidget } from "@/components/household/dashboard-widget";
import { PageContainer, PageError, PageLoading } from "@/components/layout/page-container";
import {
  useHouseholdDashboard,
  useInviteHouseholdMember,
  useLeaveHousehold,
  useMyHousehold,
} from "@/lib/api/household-hooks";
import { getDevUserId } from "@/lib/dev-user";
import { formatCurrency } from "@/lib/format";
import { toast } from "sonner";

export default function HouseholdPage() {
  const { data: household, isLoading, isError } = useMyHousehold();
  const dashboard = useHouseholdDashboard(household?.id ?? null);
  const leaveHousehold = useLeaveHousehold();
  const inviteMember = useInviteHouseholdMember();
  const [inviteContact, setInviteContact] = useState("");
  const [inviteOpen, setInviteOpen] = useState(false);
  const [leaveOpen, setLeaveOpen] = useState(false);

  const currentUserId = getDevUserId();

  if (isLoading) {
    return (
      <PageContainer>
        <PageLoading lines={1} />
      </PageContainer>
    );
  }

  if (isError) {
    return (
      <PageContainer>
        <PageError title="Couldn't load your household" description="Check your connection and try again." />
      </PageContainer>
    );
  }

  if (!household) {
    return (
      <PageContainer>
        <h1 className="mb-6 text-2xl font-bold tracking-tight text-foreground">Household</h1>
        <HouseholdEmptyState />
      </PageContainer>
    );
  }

  const me = household.members.find((m) => m.userId === currentUserId);

  async function handleInvite() {
    if (!inviteContact.trim()) return;
    try {
      await inviteMember.mutateAsync(inviteContact.trim());
      toast.success("Invite sent — they'll need to accept and choose their own sharing scope.");
      setInviteContact("");
      setInviteOpen(false);
    } catch {
      toast.error("Couldn't send that invite. Check the email or phone number and try again.");
    }
  }

  async function handleLeave() {
    try {
      await leaveHousehold.mutateAsync(household!.id);
      toast.success("You've left the household. Your individual data is unaffected.");
      setLeaveOpen(false);
    } catch {
      toast.error("Couldn't leave the household right now. Try again.");
    }
  }

  return (
    <PageContainer>
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-foreground">{household.name}</h1>
          <p className="text-sm text-muted-foreground">
            Each member owns their data — sharing is consented, scoped, and revocable at any time.
          </p>
        </div>
        <Button size="sm" onClick={() => setInviteOpen(true)}>
          <Plus /> Invite
        </Button>
      </div>

      {dashboard.data && (
        <div className="mb-6 grid grid-cols-2 gap-3">
          <HouseholdDashboardWidget
            title="Combined net worth"
            value={formatCurrency.format(dashboard.data.combinedNetWorth)}
            attribution={dashboard.data.netWorthAttribution}
            members={household.members}
            currentUserId={currentUserId}
          />
          <HouseholdDashboardWidget
            title="Combined monthly cash flow"
            value={formatCurrency.format(dashboard.data.combinedMonthlyCashFlow)}
            attribution={dashboard.data.cashFlowAttribution}
            members={household.members}
            currentUserId={currentUserId}
          />
        </div>
      )}

      <Card className="mb-6">
        <CardHeader>
          <CardTitle>Members</CardTitle>
        </CardHeader>
        <CardContent className="space-y-1">
          {household.members.map((m) => (
            <div key={m.id} className="flex items-center justify-between border-t border-border py-3 first:border-t-0">
              <div className="text-sm font-medium text-foreground">
                {m.userId === currentUserId ? "You" : m.userId.slice(0, 8)}
              </div>
              <span className="text-xs text-muted-foreground">{m.status}</span>
            </div>
          ))}
        </CardContent>
      </Card>

      {me && <SharingScopeCard householdId={household.id} scope={me.sharingScope} />}

      <div className="mt-6">
        <Button variant="outline" onClick={() => setLeaveOpen(true)}>
          <LogOut /> Leave household
        </Button>
        <p className="mt-2 text-xs text-muted-foreground">
          Leaving is always available and takes effect immediately. Your individual data and history are unaffected.
        </p>
      </div>

      <Dialog open={inviteOpen} onOpenChange={setInviteOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Invite a household member</DialogTitle>
            <DialogDescription>
              They&apos;ll need to accept and grant their own sharing consent — you can&apos;t pull in their data on
              your own.
            </DialogDescription>
          </DialogHeader>
          <Input
            placeholder="Email or phone number"
            value={inviteContact}
            onChange={(e) => setInviteContact(e.target.value)}
            onKeyDown={(e) => e.key === "Enter" && handleInvite()}
            autoFocus
          />
          <DialogFooter>
            <Button variant="outline" onClick={() => setInviteOpen(false)}>
              Cancel
            </Button>
            <Button onClick={handleInvite} disabled={inviteMember.isPending || !inviteContact.trim()}>
              {inviteMember.isPending ? "Sending…" : "Send invite"}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <ConfirmDialog
        open={leaveOpen}
        onOpenChange={setLeaveOpen}
        title={`Leave ${household.name}?`}
        description="Your data stops appearing in the shared view immediately. Your individual data and history are unaffected, and you can be invited back at any time."
        confirmLabel="Leave household"
        onConfirm={handleLeave}
        confirming={leaveHousehold.isPending}
      />
    </PageContainer>
  );
}
