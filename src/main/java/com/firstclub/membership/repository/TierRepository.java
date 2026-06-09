package com.firstclub.membership.repository;

import com.firstclub.membership.domain.TierLevel;
import com.firstclub.membership.domain.tier.TierDefinition;

import java.util.List;
import java.util.Optional;

public interface TierRepository {
    void save(TierDefinition tier);
    Optional<TierDefinition> findByLevel(TierLevel level);
    List<TierDefinition> findAllByRankDescending();
}
