package com.firstclub.membership.api.dto;

import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.benefit.Benefit;

import java.time.LocalDate;
import java.util.List;

public class SubscriptionResponse {
    private final String subscriptionId;
    private final String userId;
    private final String planId;
    private final String tierLevel;
    private final LocalDate startDate;
    private final LocalDate expiryDate;
    private final String status;
    private final boolean autoRenew;
    private final long version;
    private final List<BenefitResponse> benefits;

    public SubscriptionResponse(Subscription sub, List<Benefit> benefits) {
        this.subscriptionId = sub.getId().getValue();
        this.userId = sub.getUserId().getValue();
        this.planId = sub.getPlanId();
        this.tierLevel = sub.getTierLevel().name();
        this.startDate = sub.getStartDate();
        this.expiryDate = sub.getExpiryDate();
        this.status = sub.getStatus().name();
        this.autoRenew = sub.isAutoRenew();
        this.version = sub.getVersion();
        this.benefits = benefits.stream().map(BenefitResponse::new).toList();
    }

    public String getSubscriptionId() { return subscriptionId; }
    public String getUserId() { return userId; }
    public String getPlanId() { return planId; }
    public String getTierLevel() { return tierLevel; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getStatus() { return status; }
    public boolean isAutoRenew() { return autoRenew; }
    public long getVersion() { return version; }
    public List<BenefitResponse> getBenefits() { return benefits; }
}
