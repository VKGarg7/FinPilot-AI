const DEV_USER_ID_KEY = "finpilot.devUserId";
const DEFAULT_DEV_USER_ID = "11111111-1111-4111-8111-111111111111";

/**
 * Stand-in for a real session until AUTH-015 lands: the backend currently
 * authorizes requests via an X-User-Id header (see HeaderCurrentUserProvider).
 * Swap this for real auth once the platform login flow exists.
 */
export function getDevUserId(): string {
  if (typeof window === "undefined") {
    return DEFAULT_DEV_USER_ID;
  }
  const stored = window.localStorage.getItem(DEV_USER_ID_KEY);
  if (stored) {
    return stored;
  }
  window.localStorage.setItem(DEV_USER_ID_KEY, DEFAULT_DEV_USER_ID);
  return DEFAULT_DEV_USER_ID;
}
