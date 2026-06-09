package com.firstclub.membership.api;

import com.firstclub.membership.api.dto.*;
import com.firstclub.membership.domain.*;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.domain.vo.UserId;
import com.firstclub.membership.service.BenefitService;
import com.firstclub.membership.service.MembershipService;
import com.firstclub.membership.service.TierEvaluationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subscriptions")
public class MembershipController {
    private final MembershipService membershipService;
    private final TierEvaluationService tierEvaluationService;
    private final BenefitService benefitService;

    public MembershipController(MembershipService membershipService,
                                TierEvaluationService tierEvaluationService,
                                BenefitService benefitService) {
        this.membershipService = membershipService;
        this.tierEvaluationService = tierEvaluationService;
        this.benefitService = benefitService;
    }

    @PostMapping("/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse subscribe(@PathVariable String userId,
                                          @RequestBody @Valid SubscribeRequest req) {
        UserId uid = UserId.of(userId);
        UserActivity activity = buildActivity(uid, req.getOrderCount(), req.getSpend(), req.getCurrency(), req.getCohort());
        Subscription sub = membershipService.subscribe(uid, req.getPlanId(), parseTier(req.getTier()), activity);
        return toResponse(sub);
    }

    @GetMapping("/{userId}")
    public SubscriptionResponse getSubscription(@PathVariable String userId) {
        Subscription sub = membershipService.getSubscription(UserId.of(userId));
        return toResponse(sub);
    }

    @GetMapping("/{userId}/benefits")
    public List<BenefitResponse> getBenefits(@PathVariable String userId) {
        Subscription sub = membershipService.getSubscription(UserId.of(userId));
        return benefitService.benefitsFor(sub.getTierLevel()).stream()
                .map(BenefitResponse::new)
                .toList();
    }

    @PutMapping("/{userId}/plan")
    public SubscriptionResponse changePlan(@PathVariable String userId,
                                           @RequestBody @Valid ChangePlanRequest req) {
        Subscription sub = membershipService.changePlan(UserId.of(userId), req.getPlanId());
        return toResponse(sub);
    }

    @PutMapping("/{userId}/tier")
    public SubscriptionResponse changeTier(@PathVariable String userId,
                                           @RequestBody @Valid ChangeTierRequest req) {
        UserId uid = UserId.of(userId);
        UserActivity activity = buildActivity(uid, req.getOrderCount(), req.getSpend(), req.getCurrency(), req.getCohort());
        Subscription sub = membershipService.changeTier(uid, parseTier(req.getTier()), activity);
        return toResponse(sub);
    }

    @PostMapping("/{userId}/renew")
    public SubscriptionResponse renew(@PathVariable String userId,
                                      @RequestBody @Valid RenewRequest req) {
        Subscription sub = membershipService.renew(UserId.of(userId), req.getPlanId());
        return toResponse(sub);
    }

    @DeleteMapping("/{userId}")
    public SubscriptionResponse cancel(@PathVariable String userId) {
        Subscription sub = membershipService.cancel(UserId.of(userId));
        return toResponse(sub);
    }

    @PostMapping("/{userId}/evaluate-tier")
    public Map<String, String> evaluateTier(@PathVariable String userId,
                                            @RequestBody @Valid EvaluateTierRequest req) {
        UserId uid = UserId.of(userId);
        UserActivity activity = buildActivity(uid, req.getOrderCount(), req.getSpend(), req.getCurrency(), req.getCohort());
        TierLevel bestTier = tierEvaluationService.evaluateBestTier(activity);
        return Map.of("bestTier", bestTier.name());
    }

    private UserActivity buildActivity(UserId userId, int orderCount, String spend, String currency, String cohort) {
        return new UserActivity(userId, orderCount, Money.of(spend, currency), cohort);
    }

    private TierLevel parseTier(String tier) {
        try {
            return TierLevel.valueOf(tier.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid tier '" + tier + "'. Valid values: SILVER, GOLD, PLATINUM");
        }
    }

    private SubscriptionResponse toResponse(Subscription sub) {
        return new SubscriptionResponse(sub, benefitService.benefitsFor(sub.getTierLevel()));
    }
}
