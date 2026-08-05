package com.finpilot.backend.accountlinking.insight;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class LoggingInitialInsightTrigger implements InitialInsightTrigger {

    private static final Logger log = LoggerFactory.getLogger(LoggingInitialInsightTrigger.class);

    @Override
    public void triggerInitialInsight(UUID userId, UUID linkedAccountId) {
        log.info("TRIGGER user={} event=INITIAL_INSIGHT linkedAccountId={}", userId, linkedAccountId);
    }
}
