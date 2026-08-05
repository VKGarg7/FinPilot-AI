"use client";

import { useCallback, useState } from "react";
import { stepUpApi, type SensitiveAction, type StepUpChallenge } from "@/lib/api/step-up";
import { ApiRequestError } from "@/lib/api/client";

/**
 * Drives the step-up modal for a single sensitive action (AUTH-013): initiate a fresh
 * challenge, collect the user's response, verify it, and resolve with a redeemable
 * token to send as X-Step-Up-Token on the gated request. Cancelling or failing never
 * lets the caller proceed - the returned promise simply doesn't resolve with a token.
 */
export function useStepUp() {
  const [challenge, setChallenge] = useState<StepUpChallenge | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [verifying, setVerifying] = useState(false);
  const [resolver, setResolver] = useState<{
    resolve: (token: string) => void;
    reject: () => void;
  } | null>(null);

  const requestStepUp = useCallback((action: SensitiveAction): Promise<string> => {
    return new Promise((resolve, reject) => {
      setError(null);
      stepUpApi
        .initiate(action, "OTP_EMAIL")
        .then((issued) => {
          setChallenge(issued);
          setResolver({ resolve, reject });
        })
        .catch(() => {
          setError("Couldn't start verification — please try again");
          reject();
        });
    });
  }, []);

  const submit = useCallback(
    async (response: string) => {
      if (!challenge || !resolver) return;
      setVerifying(true);
      setError(null);
      try {
        const token = await stepUpApi.verify(challenge.challengeId, response);
        setChallenge(null);
        resolver.resolve(token.challengeId);
        setResolver(null);
      } catch (err) {
        if (err instanceof ApiRequestError && err.status === 429) {
          setError("Too many failed attempts — try again later");
          setChallenge(null);
          resolver.reject();
          setResolver(null);
          return;
        }
        const remaining = err instanceof ApiRequestError ? err.body?.remainingAttempts : undefined;
        setError(
          remaining !== undefined ? `Incorrect code — ${remaining} attempt(s) left` : "Incorrect code, try again",
        );
      } finally {
        setVerifying(false);
      }
    },
    [challenge, resolver],
  );

  const cancel = useCallback(() => {
    setChallenge(null);
    setError(null);
    resolver?.reject();
    setResolver(null);
  }, [resolver]);

  return { challenge, error, verifying, requestStepUp, submit, cancel };
}
