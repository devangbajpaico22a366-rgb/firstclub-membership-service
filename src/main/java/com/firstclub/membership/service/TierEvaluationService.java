package com.firstclub.membership.service;

import com.firstclub.membership.domain.TierLevel;
import com.firstclub.membership.domain.UserActivity;
import com.firstclub.membership.domain.tier.TierDefinition;
import com.firstclub.membership.repository.TierRepository;
import com.firstclub.membership.rules.TierRuleEngine;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public final class TierEvaluationService {
    private static final TierLevel BASE_TIER = TierLevel.SILVER;

    private final TierRepository tierRepository;
    private final TierRuleEngine ruleEngine;

    public TierEvaluationService(TierRepository tierRepository, TierRuleEngine ruleEngine) {
        this.tierRepository = Objects.requireNonNull(tierRepository);
        this.ruleEngine = Objects.requireNonNull(ruleEngine);
    }

    public TierLevel evaluateBestTier(UserActivity activity) {
        return tierRepository.findAllByRankDescending().stream()
                .filter(tier -> ruleEngine.qualifies(activity, tier))
                .map(TierDefinition::getLevel)
                .findFirst()
                .orElse(BASE_TIER);
    }

    public boolean canHoldTier(UserActivity activity, TierLevel desired) {
        return tierRepository.findByLevel(desired)
                .map(tier -> ruleEngine.qualifies(activity, tier))
                .orElse(false);
    }
}
