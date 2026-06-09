package com.firstclub.membership.service;

import com.firstclub.membership.config.MembershipConfig;
import com.firstclub.membership.domain.*;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.domain.vo.UserId;
import com.firstclub.membership.exception.*;
import com.firstclub.membership.repository.PlanRepository;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.TierRepository;
import com.firstclub.membership.repository.inmemory.*;
import com.firstclub.membership.rules.TierRuleEngine;
import com.firstclub.membership.rules.impl.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MembershipServiceTest {

    private MembershipService membershipService;
    private TierEvaluationService tierEvaluationService;
    private final UserId user = UserId.of("u1");
    private final Clock fixedClock = Clock.fixed(Instant.parse("2024-01-01T00:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        PlanRepository planRepo = new InMemoryPlanRepository();
        TierRepository tierRepo = new InMemoryTierRepository();
        SubscriptionRepository subRepo = new InMemorySubscriptionRepository();

        MembershipConfig.seedPlans(planRepo);
        MembershipConfig.seedTiers(tierRepo);

        TierRuleEngine ruleEngine = new TierRuleEngine(
                List.of(new OrderCountRule(), new MonthlySpendRule(), new CohortRule()),
                TierRuleEngine.Combinator.ALL
        );

        tierEvaluationService = new TierEvaluationService(tierRepo, ruleEngine);
        membershipService = new MembershipService(subRepo, planRepo, tierEvaluationService, fixedClock);
    }

    private UserActivity goldActivity() {
        return new UserActivity(user, 6, Money.of("2500", "INR"), "REGULAR");
    }

    @Test
    void subscribe_setsCorrectExpiryForYearlyPlan() {
        Subscription sub = membershipService.subscribe(user, "PLAN_Y", TierLevel.GOLD, goldActivity());
        assertEquals(LocalDate.of(2025, 1, 1), sub.getExpiryDate());
        assertEquals(SubscriptionStatus.ACTIVE, sub.getStatus());
        assertEquals(TierLevel.GOLD, sub.getTierLevel());
    }

    @Test
    void subscribe_rejectsDuplicateActiveSubscription() {
        membershipService.subscribe(user, "PLAN_M", TierLevel.GOLD, goldActivity());
        assertThrows(DuplicateSubscriptionException.class,
                () -> membershipService.subscribe(user, "PLAN_M", TierLevel.GOLD, goldActivity()));
    }

    @Test
    void upgrade_rejectedWhenIneligible() {
        membershipService.subscribe(user, "PLAN_M", TierLevel.GOLD, goldActivity());
        assertThrows(TierNotEligibleException.class,
                () -> membershipService.changeTier(user, TierLevel.PLATINUM, goldActivity()));
    }

    @Test
    void downgrade_alwaysAllowed() {
        membershipService.subscribe(user, "PLAN_M", TierLevel.GOLD, goldActivity());
        Subscription sub = membershipService.changeTier(user, TierLevel.SILVER, goldActivity());
        assertEquals(TierLevel.SILVER, sub.getTierLevel());
    }

    @Test
    void cancel_makesSubscriptionTerminal() {
        membershipService.subscribe(user, "PLAN_M", TierLevel.GOLD, goldActivity());
        Subscription sub = membershipService.cancel(user);
        assertEquals(SubscriptionStatus.CANCELLED, sub.getStatus());
        assertTrue(sub.getStatus().isTerminal());
    }

    @Test
    void mutationAfterCancel_throwsIllegalState() {
        membershipService.subscribe(user, "PLAN_M", TierLevel.GOLD, goldActivity());
        membershipService.cancel(user);
        assertThrows(IllegalStateException.class,
                () -> membershipService.changeTier(user, TierLevel.SILVER, goldActivity()));
    }

    @Test
    void invalidUserId_rejectedWithIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> UserId.of("invalid user id!"));
    }

    @Test
    void money_rejectsCurrencyMismatch() {
        Money inr = Money.of("100", "INR");
        Money usd = Money.of("100", "USD");
        assertThrows(IllegalArgumentException.class, () -> inr.compareTo(usd));
    }

    @Test
    void evaluateBestTier_returnsHighestQualifyingTier() {
        UserActivity activity = new UserActivity(user, 6, Money.of("2500", "INR"), "REGULAR");
        assertEquals(TierLevel.GOLD, tierEvaluationService.evaluateBestTier(activity));
    }

    @Test
    void evaluateBestTier_returnsBaseWhenNoQualification() {
        UserActivity activity = new UserActivity(user, 0, Money.of("0", "INR"), "REGULAR");
        assertEquals(TierLevel.SILVER, tierEvaluationService.evaluateBestTier(activity));
    }

    @Test
    void subscribe_setsCorrectExpiryForMonthlyPlan() {
        Subscription sub = membershipService.subscribe(user, "PLAN_M", TierLevel.GOLD, goldActivity());
        assertEquals(LocalDate.of(2024, 2, 1), sub.getExpiryDate());
    }

    @Test
    void subscribe_setsCorrectExpiryForQuarterlyPlan() {
        Subscription sub = membershipService.subscribe(user, "PLAN_Q", TierLevel.GOLD, goldActivity());
        assertEquals(LocalDate.of(2024, 4, 1), sub.getExpiryDate());
    }
}
