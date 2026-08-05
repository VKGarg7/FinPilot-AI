package com.finpilot.backend.household.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record HouseholdDashboardResponse(
        UUID householdId,
        BigDecimal combinedNetWorth,
        WidgetAttribution netWorthAttribution,
        BigDecimal combinedMonthlyCashFlow,
        WidgetAttribution cashFlowAttribution) {
}
