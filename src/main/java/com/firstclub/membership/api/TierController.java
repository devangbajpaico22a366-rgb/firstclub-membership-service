package com.firstclub.membership.api;

import com.firstclub.membership.api.dto.TierResponse;
import com.firstclub.membership.domain.TierLevel;
import com.firstclub.membership.repository.TierRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/tiers")
public class TierController {
    private final TierRepository tierRepository;

    public TierController(TierRepository tierRepository) {
        this.tierRepository = tierRepository;
    }

    @GetMapping
    public List<TierResponse> getTiers() {
        return tierRepository.findAllByRankDescending().stream()
                .map(TierResponse::new)
                .toList();
    }

    @GetMapping("/{level}")
    public TierResponse getTier(@PathVariable String level) {
        TierLevel tierLevel = parseTierLevel(level);
        return tierRepository.findByLevel(tierLevel)
                .map(TierResponse::new)
                .orElseThrow(() -> new IllegalArgumentException("Tier not configured: " + level));
    }

    private TierLevel parseTierLevel(String level) {
        try {
            return TierLevel.valueOf(level.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid tier '" + level + "'. Valid values: " + Arrays.toString(TierLevel.values()));
        }
    }
}
