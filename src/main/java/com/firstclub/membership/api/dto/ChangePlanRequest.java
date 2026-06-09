package com.firstclub.membership.api.dto;

import jakarta.validation.constraints.NotBlank;

public class ChangePlanRequest {
    @NotBlank
    private String planId;

    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }
}
