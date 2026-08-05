package com.finpilot.backend.household.web;

import com.finpilot.backend.common.security.CurrentUserProvider;
import com.finpilot.backend.household.domain.Dependent;
import com.finpilot.backend.household.domain.Household;
import com.finpilot.backend.household.domain.HouseholdInvite;
import com.finpilot.backend.household.domain.HouseholdMember;
import com.finpilot.backend.household.dto.AddDependentRequest;
import com.finpilot.backend.household.dto.DependentResponse;
import com.finpilot.backend.household.dto.HouseholdDashboardResponse;
import com.finpilot.backend.household.dto.HouseholdInviteResponse;
import com.finpilot.backend.household.dto.HouseholdMemberResponse;
import com.finpilot.backend.household.dto.HouseholdResponse;
import com.finpilot.backend.household.dto.InviteHouseholdMemberRequest;
import com.finpilot.backend.household.dto.ReviseSharingScopeRequest;
import com.finpilot.backend.household.service.DependentService;
import com.finpilot.backend.household.service.HouseholdConsentService;
import com.finpilot.backend.household.service.HouseholdDashboardService;
import com.finpilot.backend.household.service.HouseholdInviteService;
import com.finpilot.backend.household.service.HouseholdMembershipService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Household invites, membership, per-category sharing consent, dependents, and the
 * combined dashboard (PROF-008 / PROF-009). Every endpoint scopes through the
 * authenticated user's own membership — there is no administrator override into
 * another adult member's data (business rule).
 */
@RestController
@RequestMapping("/api/household")
public class HouseholdController {

    private final HouseholdInviteService inviteService;
    private final HouseholdConsentService consentService;
    private final HouseholdDashboardService dashboardService;
    private final HouseholdMembershipService membershipService;
    private final DependentService dependentService;
    private final CurrentUserProvider currentUserProvider;

    public HouseholdController(HouseholdInviteService inviteService, HouseholdConsentService consentService,
                                HouseholdDashboardService dashboardService, HouseholdMembershipService membershipService,
                                DependentService dependentService, CurrentUserProvider currentUserProvider) {
        this.inviteService = inviteService;
        this.consentService = consentService;
        this.dashboardService = dashboardService;
        this.membershipService = membershipService;
        this.dependentService = dependentService;
        this.currentUserProvider = currentUserProvider;
    }

    /** The caller's own household, or 204 if they haven't set one up yet (empty state). */
    @GetMapping("/mine")
    public ResponseEntity<HouseholdResponse> mine() {
        UUID userId = currentUserProvider.getCurrentUserId();
        return membershipService.findActiveMembership(userId)
                .map(m -> ResponseEntity.ok(toHouseholdResponse(m.getHouseholdId())))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/invites")
    public HouseholdInviteResponse invite(@Valid @RequestBody InviteHouseholdMemberRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        HouseholdInvite invite = inviteService.invite(userId, request.contact(), Instant.now());
        return HouseholdInviteResponse.from(invite);
    }

    @GetMapping("/{householdId}/invites")
    public List<HouseholdInviteResponse> listInvites(@PathVariable UUID householdId) {
        return inviteService.listForHousehold(householdId).stream().map(HouseholdInviteResponse::from).toList();
    }

    @PostMapping("/invites/{inviteId}/accept")
    public HouseholdMemberResponse acceptInvite(@PathVariable UUID inviteId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        HouseholdMember member = inviteService.accept(inviteId, userId, Instant.now());
        return HouseholdMemberResponse.from(member, consentService.getScope(member.getId()));
    }

    @PostMapping("/invites/{inviteId}/decline")
    public ResponseEntity<Void> declineInvite(@PathVariable UUID inviteId) {
        inviteService.decline(inviteId, Instant.now());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{householdId}/sharing-scope")
    public HouseholdMemberResponse reviseSharingScope(@PathVariable UUID householdId,
                                                        @Valid @RequestBody ReviseSharingScopeRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        HouseholdMember member = consentService.reviseScope(householdId, userId, request.grants(), Instant.now());
        return HouseholdMemberResponse.from(member, consentService.getScope(member.getId()));
    }

    /** Always available with no restriction (business rule) — takes effect immediately. */
    @DeleteMapping("/{householdId}/membership")
    public ResponseEntity<Void> leave(@PathVariable UUID householdId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        membershipService.leave(householdId, userId, Instant.now());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{householdId}/dashboard")
    public HouseholdDashboardResponse dashboard(@PathVariable UUID householdId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        return dashboardService.buildDashboard(householdId, userId);
    }

    @PostMapping("/{householdId}/dependents")
    public DependentResponse addDependent(@PathVariable UUID householdId, @Valid @RequestBody AddDependentRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Dependent dependent = dependentService.addDependent(householdId, userId, request.name(),
                request.educationStage(), Instant.now());
        return DependentResponse.from(dependent);
    }

    @GetMapping("/{householdId}/dependents")
    public List<DependentResponse> listDependents(@PathVariable UUID householdId) {
        return dependentService.listForHousehold(householdId).stream().map(DependentResponse::from).toList();
    }

    private HouseholdResponse toHouseholdResponse(UUID householdId) {
        Household household = membershipService.getHousehold(householdId);
        List<HouseholdMemberResponse> members = membershipService.listMembers(householdId).stream()
                .map(m -> HouseholdMemberResponse.from(m, consentService.getScope(m.getId())))
                .toList();
        return HouseholdResponse.from(household, members);
    }
}
