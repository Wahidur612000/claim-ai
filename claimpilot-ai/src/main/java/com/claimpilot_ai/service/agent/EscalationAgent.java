package com.claimpilot_ai.service.agent;

import com.claimpilot_ai.entity.Claim;
import org.springframework.stereotype.Component;

@Component
public class EscalationAgent {
    public void process(Claim claim) {
        claim.setStatus("ESCALATED");
        claim.setDecisionReason("Requires human review");
        claim.setConfidenceScore(0.60);
    }
}
