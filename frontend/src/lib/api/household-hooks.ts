"use client";

import { useQuery } from "@tanstack/react-query";
import { householdApi } from "@/lib/api/household";
import { useInvalidatingMutation } from "@/lib/api/query-utils";
import { useEnabledQuery } from "@/lib/api/use-enabled-query";
import type { DependentEducationStage, SharingScope } from "@/lib/api/household-types";

export const householdKeys = {
  mine: ["household", "mine"] as const,
  invites: (householdId: string) => ["household", householdId, "invites"] as const,
  dashboard: (householdId: string) => ["household", householdId, "dashboard"] as const,
  dependents: (householdId: string) => ["household", householdId, "dependents"] as const,
};

export function useMyHousehold() {
  return useQuery({
    queryKey: householdKeys.mine,
    queryFn: () => householdApi.getMine(),
  });
}

export function useHouseholdInvites(householdId: string | null) {
  return useEnabledQuery(
    householdId,
    householdKeys.invites(householdId ?? ""),
    (id) => householdApi.listInvites(id),
  );
}

export function useHouseholdDashboard(householdId: string | null) {
  return useEnabledQuery(
    householdId,
    householdKeys.dashboard(householdId ?? ""),
    (id) => householdApi.getDashboard(id),
  );
}

export function useHouseholdDependents(householdId: string | null) {
  return useEnabledQuery(
    householdId,
    householdKeys.dependents(householdId ?? ""),
    (id) => householdApi.listDependents(id),
  );
}

export function useInviteHouseholdMember() {
  return useInvalidatingMutation((contact: string) => householdApi.invite(contact), [householdKeys.mine]);
}

export function useAcceptHouseholdInvite() {
  return useInvalidatingMutation((inviteId: string) => householdApi.acceptInvite(inviteId), [householdKeys.mine]);
}

export function useDeclineHouseholdInvite() {
  return useInvalidatingMutation((inviteId: string) => householdApi.declineInvite(inviteId), [householdKeys.mine]);
}

export function useReviseSharingScope() {
  return useInvalidatingMutation(
    ({ householdId, grants }: { householdId: string; grants: SharingScope }) =>
      householdApi.reviseSharingScope(householdId, grants),
    [householdKeys.mine],
  );
}

export function useLeaveHousehold() {
  return useInvalidatingMutation((householdId: string) => householdApi.leave(householdId), [householdKeys.mine]);
}

export function useAddDependent(householdId: string | null) {
  return useInvalidatingMutation(
    ({ name, educationStage }: { name: string; educationStage: DependentEducationStage }) =>
      householdApi.addDependent(householdId as string, name, educationStage),
    householdId ? [householdKeys.dependents(householdId)] : [],
  );
}
