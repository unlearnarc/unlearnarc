package com.unlearnarc.generativeui.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unlearnarc.generativeui.exception.UiGenerationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class OpenAiProvider implements UiGenerationProvider {

    private final ObjectMapper mapper;
    private final String apiKey;
    private final String model;
    private final int timeoutSeconds;
    private final HttpClient client;

    public OpenAiProvider(
            ObjectMapper mapper,
            @Value("${app.ai.api-key:}") String apiKey,
            @Value("${app.ai.model:gpt-4o-mini}") String model,
            @Value("${app.generative-ui.timeout-seconds:90}") int timeoutSeconds) {
        this.mapper = mapper;
        this.apiKey = apiKey;
        this.model = model;
        this.timeoutSeconds = timeoutSeconds;
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    @Override
    public String providerName() {
        return "openai";
    }

    @Override
    public String modelName() {
        return model;
    }

    @Override
    public JsonNode generate(String systemPrompt, String userPrompt, JsonNode jsonSchema) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new UiGenerationException("OpenAI API key is not configured.");
        }
        try {
            Map<String, Object> body = Map.of(
                    "model", model,
                    "max_tokens", 4000,
                    "response_format", Map.of("type", "json_object"),
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    )
            );
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.openai.com/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .build();

            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() / 100 != 2) {
                throw new UiGenerationException("OpenAI returned HTTP " + response.statusCode());
            }
            JsonNode envelope = mapper.readTree(response.body());
            String content = envelope.path("choices").path(0).path("message").path("content").asText("");
            JsonNode node = mapper.readTree(content);
            if (node == null || !node.isObject()) {
                throw new UiGenerationException("OpenAI did not return a JSON object.");
            }
            return node;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new UiGenerationException("OpenAI generation was interrupted.", ex);
        } catch (IOException ex) {
            throw new UiGenerationException("Failed to call OpenAI: " + ex.getMessage(), ex);
        }
    }
}
