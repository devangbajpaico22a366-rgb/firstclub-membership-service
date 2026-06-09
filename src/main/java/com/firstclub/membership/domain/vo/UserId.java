package com.firstclub.membership.domain.vo;

import java.util.Objects;
import java.util.regex.Pattern;

public final class UserId {
    private static final Pattern VALID = Pattern.compile("^[A-Za-z0-9_-]{1,64}$");
    private final String value;

    public UserId(String value) {
        Objects.requireNonNull(value, "userId must not be null");
        if (!VALID.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid userId format: " + value);
        }
        this.value = value;
    }

    public static UserId of(String value) {
        return new UserId(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserId u)) return false;
        return value.equals(u.value);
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