"use client";

import { useState } from "react";
import { Users } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { useInviteHouseholdMember } from "@/lib/api/household-hooks";
import { toast } from "sonner";

/** Shown when the user has no household set up (empty state per the ticket). */
export function HouseholdEmptyState() {
  const [contact, setContact] = useState("");
  const [inviting, setInviting] = useState(false);
  const invite = useInviteHouseholdMember();

  async function handleInvite() {
    if (!contact.trim()) return;
    try {
      await invite.mutateAsync(contact.trim());
      toast.success("Invite sent — they'll need to accept and choose their own sharing scope.");
      setContact("");
      setInviting(false);
    } catch {
      toast.error("Couldn't send that invite. Check the email or phone number and try again.");
    }
  }

  return (
    <div className="flex flex-col items-center justify-center rounded-3xl border border-dashed border-border bg-card py-16 px-6 text-center shadow-soft">
      <div className="mb-4 flex size-16 items-center justify-center rounded-full bg-gradient-to-br from-primary/15 to-secondary/15">
        <Users className="size-8 text-primary" />
      </div>
      <h2 className="text-lg font-semibold text-foreground">Plan finances together</h2>
      <p className="mt-2 max-w-sm text-sm text-muted-foreground">
        Invite a household member to build a shared view of your combined net worth, cash flow, and goals — you each
        choose exactly what to share.
      </p>

      {!inviting ? (
        <Button size="lg" className="mt-6" onClick={() => setInviting(true)}>
          Invite a household member
        </Button>
      ) : (
        <div className="mt-6 flex w-full max-w-xs flex-col gap-2">
          <Input
            placeholder="Email or phone number"
            value={contact}
            onChange={(e) => setContact(e.target.value)}
            onKeyDown={(e) => e.key === "Enter" && handleInvite()}
            autoFocus
          />
          <p className="text-xs text-muted-foreground">
            They&apos;ll need to accept and grant their own sharing consent — you can&apos;t pull in their data on
            your own.
          </p>
          <div className="flex gap-2">
            <Button className="flex-1" onClick={handleInvite} disabled={invite.isPending || !contact.trim()}>
              {invite.isPending ? "Sending…" : "Send invite"}
            </Button>
            <Button variant="outline" onClick={() => setInviting(false)}>
              Cancel
            </Button>
          </div>
        </div>
      )}
    </div>
  );
}
