package com.firstclub.membership.domain;

import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.domain.vo.UserId;

import java.util.Objects;

public final class UserActivity {
    private final UserId userId;
    private final int orderCountThisMonth;
    private final Money totalSpendThisMonth;
    private final String cohort;

    public UserActivity(UserId userId, int orderCountThisMonth,
                        Money totalSpendThisMonth, String cohort) {
        this.userId = Objects.requireNonNull(userId, "userId required");
        this.totalSpendThisMonth = Objects.requireNonNull(totalSpendThisMonth, "totalSpend required");
        if (orderCountThisMonth < 0) {
            throw new IllegalArgumentException("orderCount must be >= 0");
        }
        this.orderCountThisMonth = orderCountThisMonth;
        this.cohort = cohort != null ? cohort : "";
    }

    public UserId getUserId() { return userId; }
    public int getOrderCountThisMonth() { return orderCountThisMonth; }
    public Money getTotalSpendThisMonth() { return totalSpendThisMonth; }
    public String getCohort() { return cohort; }
}
