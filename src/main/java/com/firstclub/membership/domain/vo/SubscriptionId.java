package com.firstclub.membership.domain.vo;

import java.util.UUID;

public final class SubscriptionId {
    private final String value;

    public SubscriptionId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("subscriptionId must not be blank");
        }
        this.value = value;
    }

    public static SubscriptionId generate() {
        return new SubscriptionId(UUID.randomUUID().toString());
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SubscriptionId s)) return false;
        return value.equals(s.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
