package com.claimpilot_ai.service.agent;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class HuggingFaceLlmClient {

    @Value("${hf.api.key}")
    private String apiKey;

    @Value("${hf.url}")
    private String apiUrl;

    private final WebClient webClient = WebClient.builder().build();

    @PostConstruct
    void init() {
        log.info("HuggingFace LLM initialized | url={}", apiUrl);
    }

    public String callLLM(String prompt) {

        if (apiKey == null || apiKey.isBlank()) {
            return fallback("HF_API_KEY_MISSING");
        }

        Map<String, Object> body = Map.of(
                "inputs", prompt,
                "parameters", Map.of(
                        "max_new_tokens", 300,
                        "temperature", 0.3
                )
        );

        try {
            List<?> response = webClient.post()
                    .uri(apiUrl)
                    .header("Authorization", "Bearer " + apiKey.trim())
                    .header("Content-Type", "application/json")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();

            Map<?, ?> first = (Map<?, ?>) response.get(0);
            String generated = first.get("generated_text").toString();

            return extractJson(generated);

        } catch (Exception e) {
            log.error("HuggingFace AI failed", e);
            return fallback("HF_ERROR");
        }
    }

    private String extractJson(String text) {
        int start = text.indexOf("{");
        int end = text.lastIndexOf("}");
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return fallback("INVALID_AI_RESPONSE");
    }

    private String fallback(String reason) {
        return """
        {
          "decision": "Default Decision",
          "reason": "AI unavailable (%s)",
          "confidenceScore": 0.50
        }
        """.formatted(reason);
    }
}
