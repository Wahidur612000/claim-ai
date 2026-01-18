package com.claimpilot_ai.service.agent;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;

@Slf4j
@Component
public class OllamaLlmClient {

    @Value("${ollama.base-url:http://localhost:11434}")
    private String baseUrl;

    @Value("${ollama.model:phi3}")
    private String model;

    private WebClient webClient;

    @PostConstruct
    void init() {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();

        log.info("Ollama LLM initialized | baseUrl={} | model={}", baseUrl, model);
    }

    public String callLLM(String prompt) {
        String wrappedPrompt = wrapPrompt(prompt);
        Map<String, Object> body = Map.of(
                "model", model,
                "prompt", prompt,
                "stream", false,
                "options", Map.of(
                        "num_ctx", 1024,
                        "num_predict", 120,
                        "temperature", 0.1
                )
        );


        Map<?, ?> response = webClient.post()
                .uri("/api/generate")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String raw = response.get("response").toString();
        return extractJson(raw);
    }

    /**
     * Force the model to return STRICT JSON only
     */
    private String wrapPrompt(String userPrompt) {
        return """
        You are an insurance claim decision engine.
        You MUST respond with STRICT JSON only.
        No explanation, no markdown, no text outside JSON.

        JSON schema:
        {
          "decision": "APPROVED | REJECTED | ESCALATE",
          "reason": "short explanation",
          "confidenceScore": number between 0 and 1
        }

        Claim details:
        %s
        """.formatted(userPrompt);
    }

    /**
     * Extract JSON safely even if model adds text
     */
    private String extractJson(String text) {
        int start = text.indexOf("{");
        int end = text.lastIndexOf("}");
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }

        log.warn("Invalid AI response, falling back");
        return """
        {
          "decision": "ESCALATE",
          "reason": "Invalid AI response",
          "confidenceScore": 0.5
        }
        """;
    }
}
