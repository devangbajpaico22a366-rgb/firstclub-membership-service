package com.firstclub.membership.api.dto;

import com.firstclub.membership.domain.plan.MembershipPlan;

public class PlanResponse {
    private final String planId;
    private final String planType;
    private final String price;

    public PlanResponse(MembershipPlan plan) {
        this.planId = plan.getPlanId();
        this.planType = plan.getPlanType().name();
        this.price = plan.getPrice().toString();
    }

    public String getPlanId() { return planId; }
    public String getPlanType() { return planType; }
    public String getPrice() { return price; }
}
