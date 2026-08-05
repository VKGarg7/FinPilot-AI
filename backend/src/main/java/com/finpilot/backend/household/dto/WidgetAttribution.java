package com.finpilot.backend.household.dto;

import java.util.List;
import java.util.UUID;

/**
 * Per-widget attribution required by the ticket: which members' data contributes to a
 * given combined figure, and which active members have NOT shared that category (so
 * the UI can render "You + Partner" vs. "You only, Partner has not shared this
 * category" without guessing from the numbers alone).
 */
public record WidgetAttribution(List<UUID> contributingUserIds, List<UUID> nonSharingUserIds) {
}
