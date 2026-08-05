"use client";

import { useQuery } from "@tanstack/react-query";
import { accountLinkingApi } from "@/lib/api/account-linking";
import { useInvalidatingMutation } from "@/lib/api/query-utils";
import { useEnabledQuery } from "@/lib/api/use-enabled-query";
import type { InitiateConsentRequest } from "@/lib/api/types";

export const accountLinkingKeys = {
  institutions: (query: string) => ["institutions", query] as const,
  linkedAccounts: ["linked-accounts"] as const,
  linkedAccount: (id: string) => ["linked-accounts", id] as const,
};

export function useInstitutionSearch(query: string) {
  return useQuery({
    queryKey: accountLinkingKeys.institutions(query),
    queryFn: () => accountLinkingApi.searchInstitutions(query),
  });
}

export function useLinkedAccounts() {
  return useQuery({
    queryKey: accountLinkingKeys.linkedAccounts,
    queryFn: () => accountLinkingApi.listLinkedAccounts(),
  });
}

export function useLinkedAccountDetail(accountId: string | null) {
  return useEnabledQuery(
    accountId,
    accountLinkingKeys.linkedAccount(accountId ?? ""),
    (id) => accountLinkingApi.getLinkedAccount(id),
  );
}

export function useInitiateConsent() {
  return useInvalidatingMutation((request: InitiateConsentRequest) => accountLinkingApi.initiateConsent(request), []);
}

export function useConsentCallback() {
  return useInvalidatingMutation(
    ({ consentId, authenticationCompleted }: { consentId: string; authenticationCompleted: boolean }) =>
      accountLinkingApi.submitConsentCallback(consentId, authenticationCompleted),
    [accountLinkingKeys.linkedAccounts],
  );
}

export function useRetrySync() {
  return useInvalidatingMutation(
    (accountId: string) => accountLinkingApi.retrySync(accountId),
    [accountLinkingKeys.linkedAccounts],
  );
}

export function useUnlinkAccount() {
  return useInvalidatingMutation(
    ({ accountId, stepUpToken }: { accountId: string; stepUpToken: string }) =>
      accountLinkingApi.unlinkAccount(accountId, stepUpToken),
    [accountLinkingKeys.linkedAccounts],
  );
}

export function useRenewConsent() {
  return useInvalidatingMutation(
    ({
      consentId,
      consentDurationMonths,
      stepUpToken,
    }: {
      consentId: string;
      consentDurationMonths: number;
      stepUpToken: string;
    }) => accountLinkingApi.renewConsent(consentId, consentDurationMonths, stepUpToken),
    [accountLinkingKeys.linkedAccounts],
  );
}
