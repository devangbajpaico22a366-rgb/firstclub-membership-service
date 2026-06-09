package com.firstclub.membership.domain.plan;

import com.firstclub.membership.domain.PlanType;
import com.firstclub.membership.domain.vo.Money;

import java.time.LocalDate;
import java.util.Objects;

public final class MembershipPlan {
    private final String planId;
    private final PlanType planType;
    private final Money price;

    public MembershipPlan(String planId, PlanType planType, Money price) {
        this.planId = Objects.requireNonNull(planId, "planId required");
        this.planType = Objects.requireNonNull(planType, "planType required");
        this.price = Objects.requireNonNull(price, "price required");
    }

    public LocalDate computeExpiry(LocalDate startDate) {
        return startDate.plus(planType.getBillingPeriod());
    }

    public String getPlanId() {
        return planId;
    }

    public PlanType getPlanType() {
        return planType;
    }

    public Money getPrice() {
        return price;
    }
}
