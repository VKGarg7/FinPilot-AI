package com.finpilot.backend.household.service;

import com.finpilot.backend.household.aggregation.MemberFinancialDataSource;
import com.finpilot.backend.household.aggregation.MemberFinancialSnapshot;
import com.finpilot.backend.household.domain.DataCategory;
import com.finpilot.backend.household.domain.HouseholdMember;
import com.finpilot.backend.household.dto.HouseholdDashboardResponse;
import com.finpilot.backend.household.dto.WidgetAttribution;
import com.finpilot.backend.household.exception.NotHouseholdMemberException;
import com.finpilot.backend.household.repository.HouseholdMemberRepository;
import com.finpilot.backend.household.repository.SharingConsentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Combines each member's own figures into the shared view, strictly scoped to what
 * each has separately, currently granted for that exact category — never an implied
 * or cached grant. Suspended/left members are excluded entirely (error-case rule), and
 * every combined figure carries an attribution of who contributed vs. who hasn't
 * shared, per the ticket's acceptance criteria.
 */
@Service
public class HouseholdDashboardService {

    private final HouseholdMemberRepository memberRepository;
    private final SharingConsentRepository consentRepository;
    private final MemberFinancialDataSource dataSource;

    public HouseholdDashboardService(HouseholdMemberRepository memberRepository,
                                      SharingConsentRepository consentRepository, MemberFinancialDataSource dataSource) {
        this.memberRepository = memberRepository;
        this.consentRepository = consentRepository;
        this.dataSource = dataSource;
    }

    public HouseholdDashboardResponse buildDashboard(UUID householdId, UUID requestingUserId) {
        List<HouseholdMember> activeMembers = memberRepository.findByHouseholdId(householdId).stream()
                .filter(HouseholdMember::isActive)
                .toList();

        boolean requesterIsMember = activeMembers.stream().anyMatch(m -> m.getUserId().equals(requestingUserId));
        if (!requesterIsMember) {
            throw new NotHouseholdMemberException("Not an active member of this household");
        }

        // Both net worth and cash flow are summary-level figures gated by the same
        // NET_WORTH_SUMMARY grant; TRANSACTION_DETAIL is the separate, more sensitive
        // category for line-item transaction visibility (permission rule: not implied).
        CategoryTotal netWorth = combine(activeMembers, DataCategory.NET_WORTH_SUMMARY, MemberFinancialSnapshot::netWorth);
        CategoryTotal cashFlow = combine(activeMembers, DataCategory.NET_WORTH_SUMMARY, MemberFinancialSnapshot::monthlyCashFlow);

        return new HouseholdDashboardResponse(
                householdId,
                netWorth.total(),
                new WidgetAttribution(netWorth.contributing(), netWorth.nonSharing()),
                cashFlow.total(),
                new WidgetAttribution(cashFlow.contributing(), cashFlow.nonSharing()));
    }

    private CategoryTotal combine(List<HouseholdMember> members, DataCategory category,
                                   java.util.function.Function<MemberFinancialSnapshot, BigDecimal> extractor) {
        BigDecimal total = BigDecimal.ZERO;
        List<UUID> contributing = new ArrayList<>();
        List<UUID> nonSharing = new ArrayList<>();

        for (HouseholdMember member : members) {
            boolean granted = consentRepository.findByHouseholdMemberIdAndCategory(member.getId(), category)
                    .map(c -> c.isGranted())
                    .orElse(false);
            if (granted) {
                MemberFinancialSnapshot snapshot = dataSource.snapshotFor(member.getUserId());
                total = total.add(extractor.apply(snapshot));
                contributing.add(member.getUserId());
            } else {
                nonSharing.add(member.getUserId());
            }
        }
        return new CategoryTotal(total, contributing, nonSharing);
    }

    private record CategoryTotal(BigDecimal total, List<UUID> contributing, List<UUID> nonSharing) {
    }
}
