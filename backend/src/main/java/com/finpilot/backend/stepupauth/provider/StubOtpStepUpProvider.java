package com.finpilot.backend.stepupauth.provider;

import com.finpilot.backend.common.util.HashUtils;
import com.finpilot.backend.stepupauth.domain.StepUpMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * Placeholder OTP provider standing in for real SMS/email OTP delivery infrastructure,
 * which doesn't exist in this codebase yet. Generates a real one-time code and logs it
 * (as the account-linking module's Logging* notifiers do) rather than delivering it,
 * pending the shared notification/delivery system. Follows the same fixed validity
 * window / limited resend rules as login OTP per the ticket's validation rules.
 */
@Component
public class StubOtpStepUpProvider implements StepUpVerificationProvider {

    private static final Logger log = LoggerFactory.getLogger(StubOtpStepUpProvider.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public StepUpMethod method() {
        return StepUpMethod.OTP_EMAIL;
    }

    @Override
    public StepUpChallengeSecret issueChallenge(UUID userId) {
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        log.info("STEP_UP_OTP user={} code={} (stub delivery - real SMS/email gateway pending)", userId, code);
        return new StepUpChallengeSecret(code, HashUtils.sha256Hex(code));
    }

    @Override
    public boolean verify(String userResponse, String challengeSecretHash) {
        if (userResponse == null) {
            return false;
        }
        return HashUtils.sha256Hex(userResponse).equals(challengeSecretHash);
    }
}
