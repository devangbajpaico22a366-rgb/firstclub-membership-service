package com.firstclub.membership.repository;

import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.vo.UserId;

import java.util.Optional;

public interface SubscriptionRepository {
    void save(Subscription subscription);
    Optional<Subscription> findByUserId(UserId userId);
}
