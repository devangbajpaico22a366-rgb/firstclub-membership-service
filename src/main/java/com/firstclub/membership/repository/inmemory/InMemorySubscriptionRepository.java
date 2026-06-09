package com.firstclub.membership.repository.inmemory;

import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.vo.UserId;
import com.firstclub.membership.repository.SubscriptionRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public final class InMemorySubscriptionRepository implements SubscriptionRepository {
    private final Map<UserId, Subscription> byUser = new ConcurrentHashMap<>();

    @Override
    public void save(Subscription subscription) {
        byUser.put(subscription.getUserId(), subscription);
    }

    @Override
    public Optional<Subscription> findByUserId(UserId userId) {
        return Optional.ofNullable(byUser.get(userId));
    }
}
