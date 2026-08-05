import { api } from "@/lib/api/client";
import type {
  Dependent,
  DependentEducationStage,
  Household,
  HouseholdDashboard,
  HouseholdInvite,
  HouseholdMember,
  SharingScope,
} from "@/lib/api/household-types";

export const householdApi = {
  getMine: () => api.get<Household | undefined>("/api/household/mine").then((h) => h ?? null),

  invite: (contact: string) => api.post<HouseholdInvite>("/api/household/invites", { contact }),

  listInvites: (householdId: string) => api.get<HouseholdInvite[]>(`/api/household/${householdId}/invites`),

  acceptInvite: (inviteId: string) => api.post<HouseholdMember>(`/api/household/invites/${inviteId}/accept`),

  declineInvite: (inviteId: string) => api.post<void>(`/api/household/invites/${inviteId}/decline`),

  reviseSharingScope: (householdId: string, grants: SharingScope) =>
    api.put<HouseholdMember>(`/api/household/${householdId}/sharing-scope`, { grants }),

  leave: (householdId: string) => api.delete<void>(`/api/household/${householdId}/membership`),

  getDashboard: (householdId: string) => api.get<HouseholdDashboard>(`/api/household/${householdId}/dashboard`),

  addDependent: (householdId: string, name: string, educationStage: DependentEducationStage) =>
    api.post<Dependent>(`/api/household/${householdId}/dependents`, { name, educationStage }),

  listDependents: (householdId: string) => api.get<Dependent[]>(`/api/household/${householdId}/dependents`),
};
