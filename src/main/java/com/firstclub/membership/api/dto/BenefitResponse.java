package com.firstclub.membership.api.dto;

import com.firstclub.membership.domain.benefit.Benefit;

import java.math.BigDecimal;

public class BenefitResponse {
    private final String type;
    private final String description;
    private final BigDecimal parameter;

    public BenefitResponse(Benefit benefit) {
        this.type = benefit.getType().name();
        this.description = benefit.getDescription();
        this.parameter = benefit.getParameterValue().orElse(null);
    }

    public String getType() { return type; }
    public String getDescription() { return description; }
    public BigDecimal getParameter() { return parameter; }
}
