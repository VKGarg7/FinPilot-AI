package com.finpilot.backend.stepupauth.repository;

import com.finpilot.backend.stepupauth.domain.StepUpChallenge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StepUpChallengeRepository extends JpaRepository<StepUpChallenge, UUID> {

    Optional<StepUpChallenge> findByIdAndUserId(UUID id, UUID userId);
}
