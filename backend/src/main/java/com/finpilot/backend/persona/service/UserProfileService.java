package com.finpilot.backend.persona.service;

import com.finpilot.backend.persona.domain.Persona;
import com.finpilot.backend.persona.domain.UserProfile;
import com.finpilot.backend.persona.exception.InvalidPersonaSelectionException;
import com.finpilot.backend.persona.exception.ProfileNotFoundException;
import com.finpilot.backend.persona.repository.UserProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class UserProfileService {

    private static final Logger log = LoggerFactory.getLogger(UserProfileService.class);

    private final UserProfileRepository userProfileRepository;

    public UserProfileService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    /**
     * Onboarding persona selection. A transient save failure must not leave onboarding
     * silently proceeding with an undefined persona (per the ticket's error case): it
     * falls back to the GENERIC default, flagged NOT_YET_SET so re-evaluation surfaces
     * sooner, rather than propagating the error and blocking the user.
     */
    @Transactional
    public UserProfile selectPersonaDuringOnboarding(UUID userId, Persona persona, boolean skip) {
        if (!skip && persona == null) {
            throw new InvalidPersonaSelectionException(
                    "A persona must be selected, or skip must be set to use the default");
        }
        Instant now = Instant.now();
        UserProfile profile = skip
                ? UserProfile.skippedDefault(userId, now)
                : UserProfile.userSelected(userId, persona, now);

        try {
            return userProfileRepository.save(profile);
        } catch (DataAccessException ex) {
            log.warn("Persona save failed for user {}, falling back to GENERIC/NOT_YET_SET", userId, ex);
            return userProfileRepository.save(UserProfile.systemFallback(userId, now));
        }
    }

    public UserProfile getProfile(UUID userId) {
        return userProfileRepository.findById(userId)
                .orElseThrow(() -> new ProfileNotFoundException("No profile found for user " + userId));
    }

    /** Settings change: only the account owner may change their own persona, effective immediately. */
    @Transactional
    public UserProfile changePersona(UUID userId, Persona newPersona) {
        UserProfile profile = getProfile(userId);
        profile.changePersona(newPersona, Instant.now());
        return userProfileRepository.save(profile);
    }

    @Transactional
    public UserProfile confirmPersonaUnchanged(UUID userId) {
        UserProfile profile = getProfile(userId);
        profile.confirmPersonaUnchanged(Instant.now());
        return userProfileRepository.save(profile);
    }

    @Transactional
    public UserProfile deferReevaluation(UUID userId) {
        UserProfile profile = getProfile(userId);
        profile.deferReevaluation(Instant.now());
        return userProfileRepository.save(profile);
    }

    /** Called when a major life event is detected (manual marital-status update, income-shift signal, etc). */
    @Transactional
    public UserProfile triggerLifeEventReevaluation(UUID userId) {
        UserProfile profile = getProfile(userId);
        profile.triggerLifeEventReevaluation(Instant.now());
        return userProfileRepository.save(profile);
    }
}
