import { api } from "@/lib/api/client";

export type SensitiveAction =
  | "UNLINK_ACCOUNT"
  | "EXPORT_DATA"
  | "DELETE_ACCOUNT"
  | "REVEAL_FULL_ACCOUNT_NUMBER"
  | "CHANGE_CONTACT_DETAILS"
  | "CHANGE_PAYOUT_DETAILS"
  | "REVOKE_CONSENT"
  | "RENEW_CONSENT";

export type StepUpMethod = "BIOMETRIC" | "OTP_SMS" | "OTP_EMAIL" | "PASSWORD";

export interface StepUpChallenge {
  challengeId: string;
  action: SensitiveAction;
  method: StepUpMethod;
  expiresAt: string;
  promptMessage: string;
}

export interface StepUpToken {
  challengeId: string;
  graceExpiresAt: string;
}

export const stepUpApi = {
  initiate: (action: SensitiveAction, method: StepUpMethod) =>
    api.post<StepUpChallenge>("/api/step-up", { action, method }),

  verify: (challengeId: string, response: string) =>
    api.post<StepUpToken>(`/api/step-up/${challengeId}/verify`, { response }),
};

export const STEP_UP_TOKEN_HEADER = "X-Step-Up-Token";
