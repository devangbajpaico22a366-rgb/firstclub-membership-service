package com.firstclub.membership.repository.inmemory;

import com.firstclub.membership.domain.TierLevel;
import com.firstclub.membership.domain.tier.TierDefinition;
import com.firstclub.membership.repository.TierRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public final class InMemoryTierRepository implements TierRepository {
    private final Map<TierLevel, TierDefinition> store = new ConcurrentHashMap<>();

    @Override
    public void save(TierDefinition tier) {
        store.put(tier.getLevel(), tier);
    }

    @Override
    public Optional<TierDefinition> findByLevel(TierLevel level) {
        return Optional.ofNullable(store.get(level));
    }

    @Override
    public List<TierDefinition> findAllByRankDescending() {
        return store.values().stream()
                .sorted(Comparator.comparingInt((TierDefinition t) -> t.getLevel().getRank()).reversed())
                .toList();
    }
}
