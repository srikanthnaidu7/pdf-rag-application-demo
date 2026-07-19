package com.example.pdfrag.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
public class OllamaClient {

    private final RestClient restClient;
    private final String embeddingModel;
    private final String chatModel;

    public OllamaClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.ollama.base-url}") String baseUrl,
            @Value("${app.ollama.embedding-model}") String embeddingModel,
            @Value("${app.ollama.chat-model}") String chatModel) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.embeddingModel = embeddingModel;
        this.chatModel = chatModel;
    }

    public List<Double> createEmbedding(String text) {
        JsonNode response = restClient.post()
                .uri("/api/embed")
                .body(Map.of("model", embeddingModel, "input", text))
                .retrieve()
                .body(JsonNode.class);

        JsonNode embedding = response.path("embeddings").path(0);
        if (!embedding.isArray()) {
            throw new IllegalStateException("Ollama did not return an embedding. Run: ollama pull " + embeddingModel);
        }

        List<Double> values = new ArrayList<>();
        embedding.forEach(value -> values.add(value.asDouble()));
        return values;
    }

    public String answer(String prompt) {
        JsonNode response = restClient.post()
                .uri("/api/chat")
                .body(Map.of(
                        "model", chatModel,
                        "stream", false,
                        "messages", List.of(Map.of("role", "user", "content", prompt))))
                .retrieve()
                .body(JsonNode.class);

        String answer = response.path("message").path("content").asText();
        if (!StringUtils.hasText(answer)) {
            throw new IllegalStateException("Ollama did not return an answer. Run: ollama pull " + chatModel);
        }
        return answer;
    }
}
