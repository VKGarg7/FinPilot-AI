package com.finpilot.backend.household.dto;

import com.finpilot.backend.household.domain.DataCategory;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

/** The complete desired scope, not a diff: any category omitted here is treated as revoked. */
public record ReviseSharingScopeRequest(@NotNull Map<DataCategory, Boolean> grants) {
}
