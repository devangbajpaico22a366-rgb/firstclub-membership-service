package com.firstclub.membership.domain.benefit;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

public final class Benefit {
    private final BenefitType type;
    private final String description;
    private final BigDecimal parameter;

    private Benefit(BenefitType type, String description, BigDecimal parameter) {
        this.type = Objects.requireNonNull(type, "benefit type required");
        this.description = Objects.requireNonNull(description, "description required");
        this.parameter = parameter;
    }

    public static Benefit of(BenefitType type, String description) {
        return new Benefit(type, description, null);
    }

    public static Benefit parameterized(BenefitType type, String description, BigDecimal param) {
        return new Benefit(type, description, param);
    }

    public BenefitType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public Optional<BigDecimal> getParameterValue() {
        return Optional.ofNullable(parameter);
    }

    @Override
    public String toString() {
        return type + ": " + description;
    }
}
