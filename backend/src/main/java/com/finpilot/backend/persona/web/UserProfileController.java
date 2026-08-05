package com.finpilot.backend.persona.web;

import com.finpilot.backend.common.security.CurrentUserProvider;
import com.finpilot.backend.persona.catalog.PersonaCatalog;
import com.finpilot.backend.persona.domain.Persona;
import com.finpilot.backend.persona.domain.UserProfile;
import com.finpilot.backend.persona.dto.PersonaConfigResponse;
import com.finpilot.backend.persona.dto.SelectPersonaRequest;
import com.finpilot.backend.persona.dto.UserProfileResponse;
import com.finpilot.backend.persona.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

/**
 * Onboarding persona selection and Settings persona management. Every operation is
 * scoped to the authenticated user's own profile - in a household context each member
 * sets their own persona independently, per the ticket's permission rules.
 */
@RestController
@RequestMapping("/api/profile")
public class UserProfileController {

    private final UserProfileService userProfileService;
    private final PersonaCatalog personaCatalog;
    private final CurrentUserProvider currentUserProvider;

    public UserProfileController(UserProfileService userProfileService, PersonaCatalog personaCatalog,
                                  CurrentUserProvider currentUserProvider) {
        this.userProfileService = userProfileService;
        this.personaCatalog = personaCatalog;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public UserProfileResponse getProfile() {
        UUID userId = currentUserProvider.getCurrentUserId();
        return UserProfileResponse.from(userProfileService.getProfile(userId), Instant.now());
    }

    @GetMapping("/persona-config")
    public PersonaConfigResponse getPersonaConfig() {
        UUID userId = currentUserProvider.getCurrentUserId();
        UserProfile profile = userProfileService.getProfile(userId);
        return PersonaConfigResponse.from(personaCatalog.require(profile.getPersona()));
    }

    @PostMapping("/persona")
    public UserProfileResponse selectPersona(@Valid @RequestBody SelectPersonaRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        UserProfile profile =
                userProfileService.selectPersonaDuringOnboarding(userId, request.persona(), request.skip());
        return UserProfileResponse.from(profile, Instant.now());
    }

    @PutMapping("/persona/{persona}")
    public UserProfileResponse changePersona(@PathVariable Persona persona) {
        UUID userId = currentUserProvider.getCurrentUserId();
        return UserProfileResponse.from(userProfileService.changePersona(userId, persona), Instant.now());
    }

    @PostMapping("/persona/reevaluation/confirm")
    public UserProfileResponse confirmPersonaUnchanged() {
        UUID userId = currentUserProvider.getCurrentUserId();
        return UserProfileResponse.from(userProfileService.confirmPersonaUnchanged(userId), Instant.now());
    }

    @PostMapping("/persona/reevaluation/defer")
    public UserProfileResponse deferReevaluation() {
        UUID userId = currentUserProvider.getCurrentUserId();
        return UserProfileResponse.from(userProfileService.deferReevaluation(userId), Instant.now());
    }
}
