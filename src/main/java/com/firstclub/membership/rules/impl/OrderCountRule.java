package com.firstclub.membership.rules.impl;

import com.firstclub.membership.domain.UserActivity;
import com.firstclub.membership.domain.tier.TierDefinition;
import com.firstclub.membership.rules.TierEligibilityRule;

public final class OrderCountRule implements TierEligibilityRule {
    @Override
    public boolean isSatisfied(UserActivity activity, TierDefinition tier) {
        return activity.getOrderCountThisMonth() >= tier.getMinOrders();
    }

    @Override
    public String name() {
        return "ORDER_COUNT";
    }
}
