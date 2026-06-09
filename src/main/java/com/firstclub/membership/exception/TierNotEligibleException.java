package com.firstclub.membership.exception;

import com.firstclub.membership.domain.TierLevel;

public final class TierNotEligibleException extends MembershipException {
    public TierNotEligibleException(String userId, TierLevel tier) {
        super("User " + userId + " does not qualify for tier " + tier);
    }
}
