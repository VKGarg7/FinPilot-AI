package com.finpilot.backend.accountlinking.repository;

import com.finpilot.backend.accountlinking.domain.ConsentGrant;
import com.finpilot.backend.accountlinking.domain.ConsentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsentGrantRepository extends JpaRepository<ConsentGrant, UUID> {

    List<ConsentGrant> findByUserId(UUID userId);

    Optional<ConsentGrant> findByIdAndUserId(UUID id, UUID userId);

    List<ConsentGrant> findByStatus(ConsentStatus status);
}
