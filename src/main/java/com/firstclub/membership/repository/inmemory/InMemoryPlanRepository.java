package com.firstclub.membership.repository.inmemory;

import com.firstclub.membership.domain.PlanType;
import com.firstclub.membership.domain.plan.MembershipPlan;
import com.firstclub.membership.repository.PlanRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public final class InMemoryPlanRepository implements PlanRepository {
    private final Map<String, MembershipPlan> store = new ConcurrentHashMap<>();

    @Override
    public void save(MembershipPlan plan) {
        store.put(plan.getPlanId(), plan);
    }

    @Override
    public Optional<MembershipPlan> findById(String planId) {
        return Optional.ofNullable(store.get(planId));
    }

    @Override
    public Optional<MembershipPlan> findByType(PlanType type) {
        return store.values().stream()
                .filter(p -> p.getPlanType() == type)
                .findFirst();
    }

    @Override
    public Collection<MembershipPlan> findAll() {
        return List.copyOf(store.values());
    }
}
