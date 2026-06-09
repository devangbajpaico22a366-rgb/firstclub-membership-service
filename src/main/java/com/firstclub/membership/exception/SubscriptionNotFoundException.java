package com.firstclub.membership.exception;

public final class SubscriptionNotFoundException extends MembershipException {
    public SubscriptionNotFoundException(String userId) {
        super("No subscription found for user: " + userId);
    }
}
