package com.finpilot.backend.household.domain;

/**
 * The granular, per-category sharing scope required by the ticket: a member can share
 * "net worth summary" without also sharing transaction-level detail — each category is
 * an independent grant, never implied by another.
 */
public enum DataCategory {
    NET_WORTH_SUMMARY,
    TRANSACTION_DETAIL,
    BUDGETS,
    GOALS
}
