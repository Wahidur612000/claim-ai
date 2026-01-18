package com.claimpilot_ai.service.agent;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Component
public class OpenAILlmClient {

    @Value("${openai.api.key:}")
    private String apiKey;

    @Value("${openai.url}")
    private String apiUrl;

    @Value("${openai.model}")
    private String model;

    private final WebClient webClient = WebClient.builder().build();
    @PostConstruct
    public void init() {
        log.info("LlmClient initialized | url={} | model={}", apiUrl, model);
    }
    public String callLLM(String prompt) {
        if (apiKey == null || apiKey.isBlank()) return fallback("API_KEY_MISSING");
        if (model == null || model.isBlank()) return fallback("MODEL_MISSING");

        Map<String, Object> body = Map.of(
                "model", model,
                "input", prompt
        );

        return executeRaw(body, apiKey.trim());
    }

    private String executeRaw(Map<String, Object> body, String key) {
        String json = webClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .bodyValue(body)
                .retrieve()
                // IMPORTANT: don’t hide the error body
                .onStatus(status -> status.isError(), resp ->
                        resp.bodyToMono(String.class).map(RuntimeException::new)
                )
                .bodyToMono(String.class)
                .block();

        return json; // return the raw JSON first while debugging
    }

    private String fallback(String reason) {
        return """
        {
          "decision": "ESCALATE",
          "reason": "AI unavailable (%s)",
          "confidenceScore": 0.50
        }
        """.formatted(reason);
    }
}
