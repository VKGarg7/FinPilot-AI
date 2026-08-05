"use client";

import { useMutation, useQueryClient, type QueryKey, type UseMutationOptions } from "@tanstack/react-query";

/**
 * Wraps useMutation with the "invalidate these query keys on success" shape repeated
 * across every mutation hook in this codebase. Always pass an array of query keys, even
 * for a single one - e.g. [linkedAccountsKey] or [profileKey, personaConfigKey].
 */
export function useInvalidatingMutation<TData, TVariables = void>(
  mutationFn: (variables: TVariables) => Promise<TData>,
  keysToInvalidate: QueryKey[],
  options?: Omit<UseMutationOptions<TData, unknown, TVariables>, "mutationFn" | "onSuccess">,
) {
  const queryClient = useQueryClient();

  return useMutation({
    ...options,
    mutationFn,
    onSuccess: () => {
      keysToInvalidate.forEach((key) => queryClient.invalidateQueries({ queryKey: key }));
    },
  });
}
