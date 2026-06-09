package com.firstclub.membership.exception;

public abstract class MembershipException extends RuntimeException {
    protected MembershipException(String message) {
        super(message);
    }
}
