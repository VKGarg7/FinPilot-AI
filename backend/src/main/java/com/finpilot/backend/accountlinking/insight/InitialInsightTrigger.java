package com.finpilot.backend.accountlinking.insight;

import java.util.UUID;

/**
 * Fired once a linked account's first successful sync completes, making its data
 * eligible for the AI Assistant / Financial Health Score. The actual insight-generation
 * job lives outside this module (see Epic 5's Weekly Briefing ticket).
 */
public interface InitialInsightTrigger {

    void triggerInitialInsight(UUID userId, UUID linkedAccountId);
}
