package com.firstclub.membership.rules;

import com.firstclub.membership.domain.UserActivity;
import com.firstclub.membership.domain.tier.TierDefinition;

import java.util.List;
import java.util.Objects;

public final class TierRuleEngine {

    public enum Combinator {
        ALL, ANY
    }

    private final List<TierEligibilityRule> rules;
    private final Combinator combinator;

    public TierRuleEngine(List<TierEligibilityRule> rules, Combinator combinator) {
        this.rules = List.copyOf(Objects.requireNonNull(rules, "rules required"));
        this.combinator = Objects.requireNonNull(combinator, "combinator required");
    }

    public boolean qualifies(UserActivity activity, TierDefinition tier) {
        return switch (combinator) {
            case ALL -> rules.stream().allMatch(r -> r.isSatisfied(activity, tier));
            case ANY -> rules.stream().anyMatch(r -> r.isSatisfied(activity, tier));
        };
    }
}
