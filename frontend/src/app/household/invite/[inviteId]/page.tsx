"use client";

import { use } from "react";
import { useRouter } from "next/navigation";
import { Users } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { useAcceptHouseholdInvite, useDeclineHouseholdInvite } from "@/lib/api/household-hooks";
import { ApiRequestError } from "@/lib/api/client";
import { toast } from "sonner";

/** Landing page for the accept/decline link sent in the invite email. */
export default function HouseholdInvitePage({ params }: { params: Promise<{ inviteId: string }> }) {
  const { inviteId } = use(params);
  const router = useRouter();
  const accept = useAcceptHouseholdInvite();
  const decline = useDeclineHouseholdInvite();

  async function handleAccept() {
    try {
      await accept.mutateAsync(inviteId);
      toast.success("You've joined the household. Choose what you'd like to share next.");
      router.push("/household");
    } catch (err) {
      if (err instanceof ApiRequestError && err.status === 410) {
        toast.error("This invite has expired.");
      } else {
        toast.error("Couldn't accept this invite. It may have already been used.");
      }
    }
  }

  async function handleDecline() {
    try {
      await decline.mutateAsync(inviteId);
      toast.info("Invite declined.");
      router.push("/accounts");
    } catch {
      toast.error("Couldn't decline this invite. Try again.");
    }
  }

  return (
    <main className="mx-auto w-full max-w-md flex-1 px-4 py-16">
      <Card>
        <CardContent className="flex flex-col items-center py-10 text-center">
          <div className="mb-4 flex size-16 items-center justify-center rounded-full bg-gradient-to-br from-primary/15 to-secondary/15">
            <Users className="size-8 text-primary" />
          </div>
          <h1 className="text-lg font-semibold text-foreground">Household invite</h1>
          <p className="mt-2 max-w-sm text-sm text-muted-foreground">
            Accepting joins you to their household. Nothing of yours is shared until you separately choose what to
            share, category by category, afterward.
          </p>
          <div className="mt-6 flex w-full gap-2">
            <Button variant="outline" className="flex-1" onClick={handleDecline} disabled={decline.isPending}>
              Decline
            </Button>
            <Button className="flex-1" onClick={handleAccept} disabled={accept.isPending}>
              {accept.isPending ? "Joining…" : "Accept"}
            </Button>
          </div>
        </CardContent>
      </Card>
    </main>
  );
}
