package com.firstclub.membership.config;

import com.firstclub.membership.domain.PlanType;
import com.firstclub.membership.domain.TierLevel;
import com.firstclub.membership.domain.benefit.Benefit;
import com.firstclub.membership.domain.benefit.BenefitType;
import com.firstclub.membership.domain.plan.MembershipPlan;
import com.firstclub.membership.domain.tier.TierDefinition;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.repository.PlanRepository;
import com.firstclub.membership.repository.TierRepository;
import com.firstclub.membership.rules.TierRuleEngine;
import com.firstclub.membership.rules.impl.CohortRule;
import com.firstclub.membership.rules.impl.MonthlySpendRule;
import com.firstclub.membership.rules.impl.OrderCountRule;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

@Configuration
public class MembershipConfig {
    private static final String CURRENCY = "INR";

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public TierRuleEngine tierRuleEngine() {
        return new TierRuleEngine(
                List.of(new OrderCountRule(), new MonthlySpendRule(), new CohortRule()),
                TierRuleEngine.Combinator.ALL
        );
    }

    @Bean
    public CommandLineRunner seedData(PlanRepository planRepo, TierRepository tierRepo) {
        return args -> {
            seedPlans(planRepo);
            seedTiers(tierRepo);
        };
    }

    public static void seedPlans(PlanRepository repo) {
        repo.save(new MembershipPlan("PLAN_M", PlanType.MONTHLY, Money.of("199", CURRENCY)));
        repo.save(new MembershipPlan("PLAN_Q", PlanType.QUARTERLY, Money.of("499", CURRENCY)));
        repo.save(new MembershipPlan("PLAN_Y", PlanType.YEARLY, Money.of("1799", CURRENCY)));
    }

    public static void seedTiers(TierRepository repo) {
        repo.save(TierDefinition.builder(TierLevel.SILVER)
                .minOrders(0)
                .minMonthlySpend(Money.zero(CURRENCY))
                .addBenefit(Benefit.parameterized(BenefitType.FREE_DELIVERY, "Free delivery over Rs.499", new BigDecimal("499")))
                .addBenefit(Benefit.parameterized(BenefitType.EXTRA_DISCOUNT, "5% off select items", new BigDecimal("5")))
                .build());

        repo.save(TierDefinition.builder(TierLevel.GOLD)
                .minOrders(5)
                .minMonthlySpend(Money.of("2000", CURRENCY))
                .addBenefit(Benefit.parameterized(BenefitType.FREE_DELIVERY, "Free delivery over Rs.299", new BigDecimal("299")))
                .addBenefit(Benefit.parameterized(BenefitType.EXTRA_DISCOUNT, "10% off select items", new BigDecimal("10")))
                .addBenefit(Benefit.of(BenefitType.EARLY_ACCESS, "Early access to sales"))
                .build());

        repo.save(TierDefinition.builder(TierLevel.PLATINUM)
                .minOrders(15)
                .minMonthlySpend(Money.of("10000", CURRENCY))
                .eligibleCohorts("PREMIUM", "VIP")
                .addBenefit(Benefit.parameterized(BenefitType.FREE_DELIVERY, "Always free delivery", BigDecimal.ZERO))
                .addBenefit(Benefit.parameterized(BenefitType.EXTRA_DISCOUNT, "20% off select items", new BigDecimal("20")))
                .addBenefit(Benefit.of(BenefitType.EXCLUSIVE_DEALS, "Exclusive deals and coupons"))
                .addBenefit(Benefit.of(BenefitType.PRIORITY_SUPPORT, "24x7 priority support"))
                .build());
    }
}
