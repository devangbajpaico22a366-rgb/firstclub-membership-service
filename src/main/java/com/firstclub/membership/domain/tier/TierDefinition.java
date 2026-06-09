package com.firstclub.membership.domain.tier;

import com.firstclub.membership.domain.TierLevel;
import com.firstclub.membership.domain.benefit.Benefit;
import com.firstclub.membership.domain.vo.Money;

import java.util.*;

public final class TierDefinition {
    private final TierLevel level;
    private final int minOrders;
    private final Money minMonthlySpend;
    private final Set<String> eligibleCohorts;
    private final List<Benefit> benefits;

    private TierDefinition(Builder builder) {
        this.level = Objects.requireNonNull(builder.level, "tier level required");
        this.minOrders = builder.minOrders;
        this.minMonthlySpend = Objects.requireNonNull(builder.minMonthlySpend, "minMonthlySpend required");
        this.eligibleCohorts = Collections.unmodifiableSet(new HashSet<>(builder.eligibleCohorts));
        this.benefits = Collections.unmodifiableList(new ArrayList<>(builder.benefits));
    }

    public TierLevel getLevel() { return level; }
    public int getMinOrders() { return minOrders; }
    public Money getMinMonthlySpend() { return minMonthlySpend; }
    public Set<String> getEligibleCohorts() { return eligibleCohorts; }
    public List<Benefit> getBenefits() { return benefits; }

    public boolean hasCohortRestriction() {
        return !eligibleCohorts.isEmpty();
    }

    public static Builder builder(TierLevel level) {
        return new Builder(level);
    }

    public static final class Builder {
        private final TierLevel level;
        private int minOrders = 0;
        private Money minMonthlySpend;
        private final Set<String> eligibleCohorts = new HashSet<>();
        private final List<Benefit> benefits = new ArrayList<>();

        private Builder(TierLevel level) {
            this.level = level;
        }

        public Builder minOrders(int minOrders) {
            if (minOrders < 0) throw new IllegalArgumentException("minOrders must be >= 0");
            this.minOrders = minOrders;
            return this;
        }

        public Builder minMonthlySpend(Money spend) {
            this.minMonthlySpend = spend;
            return this;
        }

        public Builder eligibleCohorts(String... cohorts) {
            this.eligibleCohorts.addAll(Arrays.asList(cohorts));
            return this;
        }

        public Builder addBenefit(Benefit benefit) {
            this.benefits.add(Objects.requireNonNull(benefit));
            return this;
        }

        public TierDefinition build() {
            if (minMonthlySpend == null) {
                throw new IllegalStateException("minMonthlySpend must be set");
            }
            return new TierDefinition(this);
        }
    }
}
