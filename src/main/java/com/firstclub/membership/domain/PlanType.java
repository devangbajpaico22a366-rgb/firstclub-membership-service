package com.firstclub.membership.domain;

import java.time.Period;

/**
 * Membership plan durations with billing period logic encapsulated.
 */
public enum PlanType {
    MONTHLY(Period.ofMonths(1)),
    QUARTERLY(Period.ofMonths(3)),
    YEARLY(Period.ofYears(1));

    private final Period billingPeriod;

    PlanType(Period billingPeriod) {
        this.billingPeriod = billingPeriod;
    }

    public Period getBillingPeriod() {
        return billingPeriod;
    }
}

