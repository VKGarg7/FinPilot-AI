import { api } from "@/lib/api/client";
import type { Persona, PersonaConfig, PersonaOption, SelectPersonaRequest, UserProfile } from "@/lib/api/persona-types";

export const personaApi = {
  listPersonas: () => api.get<PersonaOption[]>("/api/personas"),

  getProfile: () => api.get<UserProfile>("/api/profile"),

  getPersonaConfig: () => api.get<PersonaConfig>("/api/profile/persona-config"),

  selectPersona: (request: SelectPersonaRequest) => api.post<UserProfile>("/api/profile/persona", request),

  changePersona: (persona: Persona) => api.put<UserProfile>(`/api/profile/persona/${persona}`),

  confirmPersonaUnchanged: () => api.post<UserProfile>("/api/profile/persona/reevaluation/confirm"),

  deferReevaluation: () => api.post<UserProfile>("/api/profile/persona/reevaluation/defer"),
};
