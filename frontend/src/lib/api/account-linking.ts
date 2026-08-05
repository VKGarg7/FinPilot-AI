import { api } from "@/lib/api/client";
import { STEP_UP_TOKEN_HEADER } from "@/lib/api/step-up";
import type {
  ConsentInitiationResponse,
  Institution,
  InitiateConsentRequest,
  LinkedAccount,
  LinkedAccountDetail,
} from "@/lib/api/types";

function stepUpHeader(stepUpToken: string): HeadersInit {
  return { [STEP_UP_TOKEN_HEADER]: stepUpToken };
}

export const accountLinkingApi = {
  searchInstitutions: (query: string) =>
    api.get<Institution[]>(`/api/institutions${query ? `?query=${encodeURIComponent(query)}` : ""}`),

  initiateConsent: (request: InitiateConsentRequest) =>
    api.post<ConsentInitiationResponse>("/api/consents", request),

  submitConsentCallback: (consentId: string, authenticationCompleted: boolean) =>
    api.post<LinkedAccount[] | { status: string; message: string }>(`/api/consents/${consentId}/callback`, {
      authenticationCompleted,
    }),

  renewConsent: (consentId: string, consentDurationMonths: number, stepUpToken: string) =>
    api.post<ConsentInitiationResponse>(
      `/api/consents/${consentId}/renew`,
      { consentDurationMonths },
      stepUpHeader(stepUpToken),
    ),

  revokeConsent: (consentId: string, stepUpToken: string) =>
    api.post<void>(`/api/consents/${consentId}/revoke`, undefined, stepUpHeader(stepUpToken)),

  listLinkedAccounts: () => api.get<LinkedAccount[]>("/api/linked-accounts"),

  getLinkedAccount: (accountId: string) => api.get<LinkedAccountDetail>(`/api/linked-accounts/${accountId}`),

  retrySync: (accountId: string) => api.post<LinkedAccount>(`/api/linked-accounts/${accountId}/retry-sync`),

  unlinkAccount: (accountId: string, stepUpToken: string) =>
    api.delete<void>(`/api/linked-accounts/${accountId}`, stepUpHeader(stepUpToken)),
};
