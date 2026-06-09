package com.firstclub.membership.rules.impl;

import com.firstclub.membership.domain.UserActivity;
import com.firstclub.membership.domain.tier.TierDefinition;
import com.firstclub.membership.rules.TierEligibilityRule;

public final class MonthlySpendRule implements TierEligibilityRule {
    @Override
    public boolean isSatisfied(UserActivity activity, TierDefinition tier) {
        return activity.getTotalSpendThisMonth().isGreaterThanOrEqual(tier.getMinMonthlySpend());
    }

    @Override
    public String name() {
        return "MONTHLY_SPEND";
    }
}
