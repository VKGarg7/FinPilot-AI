package com.finpilot.backend.accountlinking.repository;

import com.finpilot.backend.accountlinking.domain.LinkedAccount;
import com.finpilot.backend.accountlinking.domain.LinkedAccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LinkedAccountRepository extends JpaRepository<LinkedAccount, UUID> {

    List<LinkedAccount> findByUserId(UUID userId);

    Optional<LinkedAccount> findByIdAndUserId(UUID id, UUID userId);

    Optional<LinkedAccount> findByUserIdAndAccountFingerprint(UUID userId, String accountFingerprint);

    List<LinkedAccount> findByConsentGrantId(UUID consentGrantId);

    List<LinkedAccount> findByStatus(LinkedAccountStatus status);
}
