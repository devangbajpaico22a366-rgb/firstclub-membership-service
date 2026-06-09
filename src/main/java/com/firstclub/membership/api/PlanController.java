package com.firstclub.membership.api;

import com.firstclub.membership.api.dto.PlanResponse;
import com.firstclub.membership.repository.PlanRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class PlanController {
    private final PlanRepository planRepository;

    public PlanController(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @GetMapping
    public List<PlanResponse> getPlans() {
        return planRepository.findAll().stream()
                .map(PlanResponse::new)
                .toList();
    }
}
