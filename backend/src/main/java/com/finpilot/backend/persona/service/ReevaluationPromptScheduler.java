package com.finpilot.backend.persona.service;

import com.finpilot.backend.persona.domain.UserProfile;
import com.finpilot.backend.persona.repository.UserProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Observability pass over profiles whose "Still feels like you?" prompt has become due
 * (6 months, or sooner after a detected life event). Purely informational logging - the
 * frontend determines whether to show the prompt itself via GET /api/profile on load,
 * and dismissal (confirm or defer) is what actually advances nextReevaluationDueAt.
 */
@Component
public class ReevaluationPromptScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReevaluationPromptScheduler.class);

    private final UserProfileRepository userProfileRepository;

    public ReevaluationPromptScheduler(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional(readOnly = true)
    public void logDueProfiles() {
        Instant now = Instant.now();
        List<UserProfile> due = userProfileRepository.findAll().stream()
                .filter(p -> p.shouldShowReevaluationPrompt(now))
                .toList();

        for (UserProfile profile : due) {
            log.info("PERSONA_REEVALUATION_DUE user={} persona={}", profile.getUserId(), profile.getPersona());
        }
    }
}
