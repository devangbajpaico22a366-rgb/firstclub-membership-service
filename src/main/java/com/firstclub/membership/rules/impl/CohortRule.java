package com.firstclub.membership.rules.impl;

import com.firstclub.membership.domain.UserActivity;
import com.firstclub.membership.domain.tier.TierDefinition;
import com.firstclub.membership.rules.TierEligibilityRule;

public final class CohortRule implements TierEligibilityRule {
    @Override
    public boolean isSatisfied(UserActivity activity, TierDefinition tier) {
        return !tier.hasCohortRestriction() || tier.getEligibleCohorts().contains(activity.getCohort());
    }

    @Override
    public String name() {
        return "COHORT";
    }
}
