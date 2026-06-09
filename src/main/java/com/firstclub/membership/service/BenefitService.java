package com.firstclub.membership.service;

import com.firstclub.membership.domain.TierLevel;
import com.firstclub.membership.domain.benefit.Benefit;
import com.firstclub.membership.repository.TierRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public final class BenefitService {
    private final TierRepository tierRepository;

    public BenefitService(TierRepository tierRepository) {
        this.tierRepository = Objects.requireNonNull(tierRepository);
    }

    public List<Benefit> benefitsFor(TierLevel level) {
        return tierRepository.findByLevel(level)
                .map(tier -> tier.getBenefits())
                .orElse(List.of());
    }
}
