package com.finpilot.backend.household.aggregation;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * One member's own figures, as sourced from their individual account/goal data. Never
 * exposed directly to other members — only the aggregated totals in
 * {@link com.finpilot.backend.household.dto.HouseholdDashboardResponse} are, and only
 * for the categories that member has separately granted.
 */
public record MemberFinancialSnapshot(UUID userId, BigDecimal netWorth, BigDecimal monthlyCashFlow) {
}
