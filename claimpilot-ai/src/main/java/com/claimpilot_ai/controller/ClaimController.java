package com.claimpilot_ai.controller;

import com.claimpilot_ai.entity.Claim;
import com.claimpilot_ai.service.ClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    public Claim submitClaim(@RequestBody Claim claim) {
        return claimService.submitClaim(claim);
    }

    @PostMapping("/{id}/process")
    public Claim processClaim(@PathVariable String id) {
        return claimService.processClaim(id);
    }

    @GetMapping("/{id}")
    public Claim getClaim(@PathVariable String id) {
        return claimService.getClaim(id);
    }
}

