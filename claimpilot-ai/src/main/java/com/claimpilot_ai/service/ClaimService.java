package com.claimpilot_ai.service;

import com.claimpilot_ai.entity.Claim;
import com.claimpilot_ai.entity.ClaimDecision;
import com.claimpilot_ai.repository.ClaimRepository;
import com.claimpilot_ai.service.agent.DecisionAgent;
import com.claimpilot_ai.service.agent.EscalationAgent;
import com.claimpilot_ai.service.agent.IntakeAgent;
import com.claimpilot_ai.service.agent.ValidationAgent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository repository;
    private final IntakeAgent intakeAgent;
    private final ValidationAgent validationAgent;
    private final DecisionAgent decisionAgent;
    private final EscalationAgent escalationAgent;

    public Claim submitClaim(Claim claim) {
        claim.setStatus("SUBMITTED");
        return repository.save(claim);
    }

    public Claim processClaim(String id) {

        Claim claim = getClaim(id);

        intakeAgent.process(claim);

        boolean isValid = validationAgent.process(claim);

        if (!isValid) {
            return repository.save(claim); // STOP processing, return result
        }

        ClaimDecision decision = decisionAgent.process(claim);

        if ("ESCALATE".equals(decision.getDecision())) {
            escalationAgent.process(claim);
        } else {
            claim.setStatus(decision.getDecision());
            claim.setDecisionReason(decision.getReason());
            claim.setConfidenceScore(decision.getConfidenceScore());
        }

        return repository.save(claim);
    }


    public Claim getClaim(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
    }
}
