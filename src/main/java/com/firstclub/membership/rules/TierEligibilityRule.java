package com.firstclub.membership.rules;

import com.firstclub.membership.domain.UserActivity;
import com.firstclub.membership.domain.tier.TierDefinition;

@FunctionalInterface
public interface TierEligibilityRule {
    boolean isSatisfied(UserActivity activity, TierDefinition tier);

    default String name() {
        return getClass().getSimpleName();
    }
}
