package com.finpilot.backend.household.aggregation;

import java.util.UUID;

/**
 * Boundary to the modules that own the actual figures (linked accounts / net worth,
 * cash flow, goals) — none of which exist as queryable read models in this codebase
 * yet. Kept behind an interface, like AccountAggregatorClient, so the aggregation
 * logic here (scope-filtering and attribution) can be built and tested against a stub
 * today and swapped for the real modules (M04 Dashboard, M12 Goal Planning) later.
 */
public interface MemberFinancialDataSource {

    MemberFinancialSnapshot snapshotFor(UUID userId);
}
