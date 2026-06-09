package com.firstclub.membership.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class SubscribeRequest {
    @NotBlank
    private String planId;
    @NotBlank
    private String tier;
    @Min(0)
    private int orderCount;
    @NotBlank
    private String spend;
    @NotBlank
    private String currency;
    private String cohort;

    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }
    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }
    public int getOrderCount() { return orderCount; }
    public void setOrderCount(int orderCount) { this.orderCount = orderCount; }
    public String getSpend() { return spend; }
    public void setSpend(String spend) { this.spend = spend; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getCohort() { return cohort; }
    public void setCohort(String cohort) { this.cohort = cohort; }
}
