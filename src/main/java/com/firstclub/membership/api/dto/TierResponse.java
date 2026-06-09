package com.firstclub.membership.api.dto;

import com.firstclub.membership.domain.tier.TierDefinition;

import java.util.List;
import java.util.Set;

public class TierResponse {
    private final String level;
    private final int rank;
    private final int minOrders;
    private final String minMonthlySpend;
    private final Set<String> eligibleCohorts;
    private final List<BenefitResponse> benefits;

    public TierResponse(TierDefinition tier) {
        this.level = tier.getLevel().name();
        this.rank = tier.getLevel().getRank();
        this.minOrders = tier.getMinOrders();
        this.minMonthlySpend = tier.getMinMonthlySpend().toString();
        this.eligibleCohorts = tier.getEligibleCohorts();
        this.benefits = tier.getBenefits().stream().map(BenefitResponse::new).toList();
    }

    public String getLevel() { return level; }
    public int getRank() { return rank; }
    public int getMinOrders() { return minOrders; }
    public String getMinMonthlySpend() { return minMonthlySpend; }
    public Set<String> getEligibleCohorts() { return eligibleCohorts; }
    public List<BenefitResponse> getBenefits() { return benefits; }
}
