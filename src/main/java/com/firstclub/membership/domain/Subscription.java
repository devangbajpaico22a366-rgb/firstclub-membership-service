package com.firstclub.membership.domain;

import com.firstclub.membership.domain.vo.SubscriptionId;
import com.firstclub.membership.domain.vo.UserId;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

public final class Subscription {
    private final SubscriptionId id;
    private final UserId userId;
    private String planId;
    private TierLevel tierLevel;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private SubscriptionStatus status;
    private boolean autoRenew;
    private long version;

    private Subscription(SubscriptionId id, UserId userId, String planId,
                         TierLevel tierLevel, LocalDate startDate, LocalDate expiryDate) {
        this.id = id;
        this.userId = userId;
        this.planId = planId;
        this.tierLevel = tierLevel;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.status = SubscriptionStatus.ACTIVE;
        this.autoRenew = true;
        this.version = 0;
    }

    public static Subscription create(UserId userId, String planId, TierLevel tier,
                                      LocalDate start, LocalDate expiry) {
        Objects.requireNonNull(userId, "userId required");
        Objects.requireNonNull(planId, "planId required");
        Objects.requireNonNull(tier, "tier required");
        Objects.requireNonNull(start, "startDate required");
        Objects.requireNonNull(expiry, "expiryDate required");
        if (!expiry.isAfter(start)) {
            throw new IllegalArgumentException("Expiry must be after start date");
        }
        return new Subscription(SubscriptionId.generate(), userId, planId, tier, start, expiry);
    }

    public void changePlan(String newPlanId, LocalDate newStart, LocalDate newExpiry) {
        ensureMutable();
        this.planId = Objects.requireNonNull(newPlanId, "planId required");
        this.startDate = Objects.requireNonNull(newStart);
        this.expiryDate = Objects.requireNonNull(newExpiry);
        bumpVersion();
    }

    public void changeTier(TierLevel newTier) {
        ensureMutable();
        this.tierLevel = Objects.requireNonNull(newTier, "tier required");
        bumpVersion();
    }

    public void cancel() {
        transitionTo(SubscriptionStatus.CANCELLED);
        this.autoRenew = false;
    }

    public void refreshExpiryStatus(Clock clock) {
        if (status == SubscriptionStatus.ACTIVE && LocalDate.now(clock).isAfter(expiryDate)) {
            transitionTo(SubscriptionStatus.EXPIRED);
        }
    }

    public boolean isActive(Clock clock) {
        return status == SubscriptionStatus.ACTIVE && !LocalDate.now(clock).isAfter(expiryDate);
    }

    private void ensureMutable() {
        if (status.isTerminal()) {
            throw new IllegalStateException("Cannot modify a " + status + " subscription");
        }
    }

    private void transitionTo(SubscriptionStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new IllegalStateException("Illegal transition: " + status + " -> " + target);
        }
        this.status = target;
        bumpVersion();
    }

    private void bumpVersion() {
        this.version++;
    }

    public SubscriptionId getId() { return id; }
    public UserId getUserId() { return userId; }
    public String getPlanId() { return planId; }
    public TierLevel getTierLevel() { return tierLevel; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public SubscriptionStatus getStatus() { return status; }
    public boolean isAutoRenew() { return autoRenew; }
    public long getVersion() { return version; }
}
