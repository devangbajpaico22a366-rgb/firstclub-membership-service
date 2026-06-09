package com.firstclub.membership.exception;

public final class DuplicateSubscriptionException extends MembershipException {
    public DuplicateSubscriptionException(String userId) {
        super("User already has an active subscription: " + userId);
    }
}
