"use client";

import { useQuery, type QueryKey, type UseQueryOptions } from "@tanstack/react-query";

/**
 * Wraps useQuery for the common "only run when an id is present" pattern repeated
 * across detail/dashboard hooks. Pass the nullable id and the queryFn; the query is
 * disabled until the id is non-null.
 */
export function useEnabledQuery<TData, TId>(
  id: TId | null,
  queryKey: QueryKey,
  queryFn: (id: TId) => Promise<TData>,
  options?: Omit<UseQueryOptions<TData, unknown, TData, QueryKey>, "queryKey" | "queryFn" | "enabled">,
) {
  return useQuery({
    ...options,
    queryKey,
    queryFn: () => queryFn(id as TId),
    enabled: !!id,
  });
}