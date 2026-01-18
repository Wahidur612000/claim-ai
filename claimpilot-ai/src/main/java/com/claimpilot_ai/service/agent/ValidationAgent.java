package com.claimpilot_ai.service.agent;

import com.claimpilot_ai.entity.Claim;
import org.springframework.stereotype.Component;

@Component
public class ValidationAgent {

    public boolean process(Claim claim) {

        if (!Boolean.TRUE.equals(claim.getDocumentsProvided())) {
            claim.setStatus("REJECTED");
            claim.setDecisionReason("Missing required documents");
            claim.setConfidenceScore(0.95);
            return false; // validation failed
        }

        return true; // validation passed
    }
}
