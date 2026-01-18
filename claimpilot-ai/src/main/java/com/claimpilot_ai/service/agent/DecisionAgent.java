package com.claimpilot_ai.service.agent;

import com.claimpilot_ai.entity.Claim;
import com.claimpilot_ai.entity.ClaimDecision;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DecisionAgent {

    private final OpenAILlmClient llmClient;
    private final HuggingFaceLlmClient hfLlmClient;
    private final OllamaLlmClient ollamaLlmClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ClaimDecision process(Claim claim) {

        log.info("DecisionAgent started for claimId={}", claim.getId());

        String prompt = buildPrompt(claim);

        try {
            log.debug("Sending prompt to LLM for claimId={}", claim.getId());

            String response = ollamaLlmClient.callLLM(prompt);

            log.debug("Raw LLM response for claimId={}: {}", claim.getId(), response);

            ClaimDecision decision =
                    objectMapper.readValue(response, ClaimDecision.class);

            log.info(
                    "AI decision completed for claimId={} | decision={} | confidence={}",
                    claim.getId(),
                    decision.getDecision(),
                    decision.getConfidenceScore()
            );

            return decision;

        } catch (Exception e) {

            log.error(
                    "AI decision failed for claimId={}. Falling back to ESCALATE.",
                    claim.getId(),
                    e
            );

            return new ClaimDecision(
                    "ESCALATE",
                    "AI decision unavailable",
                    0.50
            );
        }
    }

    private String buildPrompt(Claim claim) {

        log.debug("Building AI prompt for claimId={}", claim.getId());

        return """
    You are a healthcare insurance claim decision agent.

    You MUST strictly follow these BUSINESS RULES before making a decision:

    RULES:
    1. If the claim amount is greater than or equal to 50,000 AND the diagnosis involves a surgical procedure,
       the decision MUST be "ESCALATE".
    2. If required documents are NOT provided, the decision MUST be "ESCALATE".
    3. Only low-risk, non-surgical claims with complete documents and amount below 30,000
       can be "APPROVED".
    4. If the claim clearly violates policy conditions, the decision should be "REJECTED".
    5. If there is any uncertainty or risk, choose "ESCALATE".

    You MUST return STRICT JSON only, with NO extra text, NO explanation outside JSON.

    JSON FORMAT:
    {
      "decision": "APPROVED | REJECTED | ESCALATE",
      "reason": "short explanation based on the rules",
      "confidenceScore": number between 0 and 1
    }

    Claim Details:
    Patient: %s
    Policy Number: %s
    Amount: %.2f
    Diagnosis: %s
    Documents Provided: %s
    """
                .formatted(
                        claim.getPatientName(),
                        claim.getPolicyNumber(),
                        claim.getAmount(),
                        claim.getDiagnosis(),
                        claim.getDocumentsProvided()
                );
    }
}
