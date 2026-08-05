package com.finpilot.backend.household.service;

import com.finpilot.backend.household.domain.HouseholdMember;
import com.finpilot.backend.household.exception.NotHouseholdMemberException;
import com.finpilot.backend.household.repository.HouseholdMemberRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class HouseholdMemberLookup {

    private final HouseholdMemberRepository memberRepository;

    public HouseholdMemberLookup(HouseholdMemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }


    public HouseholdMember requireMember(UUID householdId, UUID userId) {
        List<HouseholdMember> members = memberRepository.findByHouseholdIdAndUserIdOrderByJoinedAtAsc(householdId, userId);
        if (members.isEmpty()) {
            throw new NotHouseholdMemberException("Not a member of this household");
        }
        return members.get(0);
    }

    public HouseholdMember requireActiveMember(UUID householdId, UUID userId) {
        HouseholdMember member = requireMember(householdId, userId);
        if (!member.isActive()) {
            throw new NotHouseholdMemberException("Not an active member of this household");
        }
        return member;
    }
}
