package com.finpilot.backend.household.aggregation;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/** Placeholder standing in for the real net-worth/cash-flow/goals modules (M04, M12). */
@Component
public class StubMemberFinancialDataSource implements MemberFinancialDataSource {

    @Override
    public MemberFinancialSnapshot snapshotFor(UUID userId) {
        return new MemberFinancialSnapshot(userId, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
