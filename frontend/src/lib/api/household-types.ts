export type DataCategory = "NET_WORTH_SUMMARY" | "TRANSACTION_DETAIL" | "BUDGETS" | "GOALS";

export type HouseholdMemberStatus = "ACTIVE" | "LEFT" | "SUSPENDED";

export type HouseholdInviteStatus = "PENDING" | "ACCEPTED" | "DECLINED" | "EXPIRED";

export type DependentEducationStage =
  | "PRE_SCHOOL"
  | "PRIMARY_SCHOOL"
  | "SECONDARY_SCHOOL"
  | "HIGHER_EDUCATION"
  | "NOT_APPLICABLE";

export type SharingScope = Record<DataCategory, boolean>;

export interface HouseholdMember {
  id: string;
  userId: string;
  status: HouseholdMemberStatus;
  joinedAt: string;
  sharingScope: SharingScope;
}

export interface Household {
  id: string;
  name: string;
  members: HouseholdMember[];
}

export interface HouseholdInvite {
  id: string;
  householdId: string;
  invitedContact: string;
  status: HouseholdInviteStatus;
  expiresAt: string;
}

export interface WidgetAttribution {
  contributingUserIds: string[];
  nonSharingUserIds: string[];
}

export interface HouseholdDashboard {
  householdId: string;
  combinedNetWorth: number;
  netWorthAttribution: WidgetAttribution;
  combinedMonthlyCashFlow: number;
  cashFlowAttribution: WidgetAttribution;
}

export interface Dependent {
  id: string;
  name: string;
  educationStage: DependentEducationStage;
}
