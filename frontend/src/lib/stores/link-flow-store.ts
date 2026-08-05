import { create } from "zustand";
import type { ConsentScope, Institution, LinkedAccount } from "@/lib/api/types";

export type ConsentCallbackResult = LinkedAccount[] | { status: string; message: string };

interface LinkFlowState {
  selectedInstitution: Institution | null;
  scope: ConsentScope;
  lookbackPeriodMonths: number;
  consentDurationMonths: number;
  consentId: string | null;
  authenticationRedirectUrl: string | null;
  callbackResult: ConsentCallbackResult | null;
  selectInstitution: (institution: Institution) => void;
  setScope: (scope: ConsentScope) => void;
  setLookbackPeriodMonths: (months: number) => void;
  setConsentDurationMonths: (months: number) => void;
  beginAuthentication: (consentId: string, redirectUrl: string) => void;
  setCallbackResult: (result: ConsentCallbackResult) => void;
  reset: () => void;
}

const initialState = {
  selectedInstitution: null,
  scope: "BALANCE_AND_TRANSACTIONS" as ConsentScope,
  lookbackPeriodMonths: 12,
  consentDurationMonths: 12,
  consentId: null,
  authenticationRedirectUrl: null,
  callbackResult: null,
};

export const useLinkFlowStore = create<LinkFlowState>((set) => ({
  ...initialState,
  selectInstitution: (institution) => set({ selectedInstitution: institution }),
  setScope: (scope) => set({ scope }),
  setLookbackPeriodMonths: (lookbackPeriodMonths) => set({ lookbackPeriodMonths }),
  setConsentDurationMonths: (consentDurationMonths) => set({ consentDurationMonths }),
  beginAuthentication: (consentId, authenticationRedirectUrl) =>
    set({ consentId, authenticationRedirectUrl }),
  setCallbackResult: (callbackResult) => set({ callbackResult }),
  reset: () => set(initialState),
}));
