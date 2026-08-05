export type ConsentScope = "BALANCE_ONLY" | "BALANCE_AND_TRANSACTIONS";

export type ConsentStatus = "PENDING" | "ACTIVE" | "EXPIRED" | "REVOKED" | "SUPERSEDED";

export type LinkedAccountStatus =
  | "SYNCING"
  | "LINKED"
  | "SYNC_FAILED"
  | "EXPIRED"
  | "TEMPORARILY_UNAVAILABLE"
  | "UNLINKED";

export type AccountType =
  | "SAVINGS"
  | "CURRENT"
  | "SALARY"
  | "FIXED_DEPOSIT"
  | "RECURRING_DEPOSIT"
  | "CREDIT_CARD"
  | "LOAN";

export interface Institution {
  id: string;
  name: string;
  logoUrl: string | null;
  supported: boolean;
}

export interface InitiateConsentRequest {
  institutionId: string;
  scope: ConsentScope;
  lookbackPeriodMonths: number;
  consentDurationMonths: number;
}

export interface ConsentInitiationResponse {
  consentId: string;
  authenticationRedirectUrl: string | null;
}

export interface LinkedAccount {
  id: string;
  institutionId: string;
  maskedAccountNumber: string;
  accountType: AccountType;
  status: LinkedAccountStatus;
  lastSyncedAt: string | null;
  linkedAt: string;
  consentGrantId: string;
}

export interface LinkedAccountDetail {
  id: string;
  institutionId: string;
  maskedAccountNumber: string;
  accountType: AccountType;
  status: LinkedAccountStatus;
  lastSyncedAt: string | null;
  linkedAt: string;
  consentGrantId: string;
  consentScope: ConsentScope;
  lookbackPeriodMonths: number;
  consentExpiresAt: string;
  consentStatus: ConsentStatus;
  renewalAvailable: boolean;
}

export interface ApiError {
  error: string;
  message: string;
  existingLinkedAccountId?: string;
  action?: string;
  remainingAttempts?: number;
}
