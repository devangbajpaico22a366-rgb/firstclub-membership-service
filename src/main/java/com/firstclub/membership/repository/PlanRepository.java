package com.firstclub.membership.repository;

import com.firstclub.membership.domain.PlanType;
import com.firstclub.membership.domain.plan.MembershipPlan;

import java.util.Collection;
import java.util.Optional;

public interface PlanRepository {
    void save(MembershipPlan plan);
    Optional<MembershipPlan> findById(String planId);
    Optional<MembershipPlan> findByType(PlanType type);
    Collection<MembershipPlan> findAll();
}
