package com.firstclub.membership.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Subscription lifecycle states with enforced transition rules.
 * Terminal states (EXPIRED, CANCELLED) cannot transition further.
 */
public enum SubscriptionStatus {
    ACTIVE,
    EXPIRED,
    CANCELLED;

    private static final Set<SubscriptionStatus> TERMINAL = EnumSet.of(EXPIRED, CANCELLED);

    public boolean canTransitionTo(SubscriptionStatus target) {
        if (TERMINAL.contains(this)) {
            return false;
        }
        return this != target;
    }

    public boolean isTerminal() {
        return TERMINAL.contains(this);
    }
}

