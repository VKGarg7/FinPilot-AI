"use client";

import { useQuery } from "@tanstack/react-query";
import { personaApi } from "@/lib/api/persona";
import { useInvalidatingMutation } from "@/lib/api/query-utils";
import type { Persona } from "@/lib/api/persona-types";

export const personaKeys = {
  personas: ["personas"] as const,
  profile: ["profile"] as const,
  personaConfig: ["profile", "persona-config"] as const,
};

export function usePersonaOptions() {
  return useQuery({
    queryKey: personaKeys.personas,
    queryFn: () => personaApi.listPersonas(),
    staleTime: Infinity,
  });
}

export function useUserProfile(options?: { enabled?: boolean }) {
  return useQuery({
    queryKey: personaKeys.profile,
    queryFn: () => personaApi.getProfile(),
    enabled: options?.enabled,
    retry: false,
  });
}

export function usePersonaConfig() {
  return useQuery({
    queryKey: personaKeys.personaConfig,
    queryFn: () => personaApi.getPersonaConfig(),
  });
}

export function useSelectPersona() {
  return useInvalidatingMutation(personaApi.selectPersona, [personaKeys.profile, personaKeys.personaConfig]);
}

export function useChangePersona() {
  return useInvalidatingMutation(
    (persona: Persona) => personaApi.changePersona(persona),
    [personaKeys.profile, personaKeys.personaConfig],
  );
}

export function useConfirmPersonaUnchanged() {
  return useInvalidatingMutation(() => personaApi.confirmPersonaUnchanged(), [personaKeys.profile]);
}

export function useDeferReevaluation() {
  return useInvalidatingMutation(() => personaApi.deferReevaluation(), [personaKeys.profile]);
}
