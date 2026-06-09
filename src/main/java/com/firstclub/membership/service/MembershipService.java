package com.firstclub.membership.service;

import com.firstclub.membership.concurrency.KeyedLockManager;
import com.firstclub.membership.domain.*;
import com.firstclub.membership.domain.plan.MembershipPlan;
import com.firstclub.membership.domain.vo.UserId;
import com.firstclub.membership.exception.*;
import com.firstclub.membership.repository.PlanRepository;
import com.firstclub.membership.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

@Service
public final class MembershipService {
    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final TierEvaluationService tierEvaluationService;
    private final Clock clock;
    private final KeyedLockManager<UserId> lockManager = new KeyedLockManager<>();

    public MembershipService(SubscriptionRepository subscriptionRepository,
                             PlanRepository planRepository,
                             TierEvaluationService tierEvaluationService,
                             Clock clock) {
        this.subscriptionRepository = Objects.requireNonNull(subscriptionRepository);
        this.planRepository = Objects.requireNonNull(planRepository);
        this.tierEvaluationService = Objects.requireNonNull(tierEvaluationService);
        this.clock = Objects.requireNonNull(clock);
    }

    public Subscription subscribe(UserId userId, String planId, TierLevel tier, UserActivity activity) {
        return lockManager.withLock(userId, () -> {
            assertNoActiveSubscription(userId);
            MembershipPlan plan = requirePlan(planId);
            assertEligible(activity, tier);
            LocalDate start = LocalDate.now(clock);
            Subscription sub = Subscription.create(userId, planId, tier, start, plan.computeExpiry(start));
            subscriptionRepository.save(sub);
            return sub;
        });
    }

    public Subscription changePlan(UserId userId, String newPlanId) {
        return lockManager.withLock(userId, () -> {
            Subscription sub = requireActiveSubscription(userId);
            MembershipPlan plan = requirePlan(newPlanId);
            LocalDate start = LocalDate.now(clock);
            sub.changePlan(newPlanId, start, plan.computeExpiry(start));
            subscriptionRepository.save(sub);
            return sub;
        });
    }

    public Subscription changeTier(UserId userId, TierLevel newTier, UserActivity activity) {
        return lockManager.withLock(userId, () -> {
            Subscription sub = requireActiveSubscription(userId);
            if (newTier == sub.getTierLevel()) {
                throw new IllegalArgumentException("User is already on tier " + newTier);
            }
            if (newTier.isHigherThan(sub.getTierLevel())) {
                assertEligible(activity, newTier);
            }
            sub.changeTier(newTier);
            subscriptionRepository.save(sub);
            return sub;
        });
    }

    public Subscription cancel(UserId userId) {
        return lockManager.withLock(userId, () -> {
            Subscription sub = requireActiveSubscription(userId);
            sub.cancel();
            subscriptionRepository.save(sub);
            return sub;
        });
    }

    /**
     * Renews an expired or cancelled subscription using the specified plan.
     * Retains the user's current tier level — they do not need to re-qualify.
     */
    public Subscription renew(UserId userId, String newPlanId) {
        return lockManager.withLock(userId, () -> {
            Subscription existing = subscriptionRepository.findByUserId(userId)
                    .orElseThrow(() -> new SubscriptionNotFoundException(userId.getValue()));
            existing.refreshExpiryStatus(clock);
            if (existing.isActive(clock)) {
                throw new IllegalStateException(
                        "Subscription is still active (expires " + existing.getExpiryDate() + "). " +
                        "Change plan instead of renewing.");
            }
            MembershipPlan plan = requirePlan(newPlanId);
            LocalDate start = LocalDate.now(clock);
            Subscription renewed = Subscription.create(
                    userId, newPlanId, existing.getTierLevel(), start, plan.computeExpiry(start));
            subscriptionRepository.save(renewed);
            return renewed;
        });
    }

    public Subscription getSubscription(UserId userId) {
        Subscription sub = subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new SubscriptionNotFoundException(userId.getValue()));
        sub.refreshExpiryStatus(clock);
        return sub;
    }

    private void assertNoActiveSubscription(UserId userId) {
        subscriptionRepository.findByUserId(userId).ifPresent(existing -> {
            existing.refreshExpiryStatus(clock);
            if (existing.isActive(clock)) {
                throw new DuplicateSubscriptionException(userId.getValue());
            }
        });
    }

    private Subscription requireActiveSubscription(UserId userId) {
        Subscription sub = getSubscription(userId);
        if (!sub.isActive(clock)) {
            throw new IllegalStateException("Subscription is not active (status=" + sub.getStatus() + ")");
        }
        return sub;
    }

    private MembershipPlan requirePlan(String planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException(planId));
    }

    private void assertEligible(UserActivity activity, TierLevel tier) {
        if (!tierEvaluationService.canHoldTier(activity, tier)) {
            throw new TierNotEligibleException(activity.getUserId().getValue(), tier);
        }
    }
}
