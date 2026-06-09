package com.firstclub.membership.exception;

public final class PlanNotFoundException extends MembershipException {
    public PlanNotFoundException(String planId) {
        super("Plan not found: " + planId);
    }
}
