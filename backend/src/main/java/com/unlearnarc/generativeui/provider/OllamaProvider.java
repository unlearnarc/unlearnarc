package com.unlearnarc.generativeui.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unlearnarc.generativeui.exception.UiGenerationException;
import com.unlearnarc.generativeui.registry.UiToolExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

@Slf4j
@Component
public class OllamaProvider implements UiGenerationProvider {

    private static final int MAX_TOOL_ROUNDS = 6;

    private final ObjectMapper mapper;
    private final String baseUrl;
    private final String model;
    private final int timeoutSeconds;
    private final HttpClient client;

    public OllamaProvider(
            ObjectMapper mapper,
            @Value("${app.generative-ui.ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${app.generative-ui.ollama.model:gpt-oss:20b}") String model,
            @Value("${app.generative-ui.timeout-seconds:90}") int timeoutSeconds) {
        this.mapper = mapper;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.model = model;
        this.timeoutSeconds = timeoutSeconds;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public String providerName() {
        return "ollama";
    }

    @Override
    public String modelName() {
        return model;
    }

    @Override
    public JsonNode generate(String systemPrompt, String userPrompt, JsonNode jsonSchema) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));
        JsonNode envelope = callChat(messages, null, true);
        String content = envelope.path("message").path("content").asText("");
        return parseJsonContent(content);
    }

    @Override
    public JsonNode generateWithTools(
            String systemPrompt,
            String userPrompt,
            JsonNode jsonSchema,
            String studentId,
            UiToolExecutor toolExecutor) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));

        List<Map<String, Object>> tools = toolExecutor.toolDefinitions();

        for (int round = 0; round < MAX_TOOL_ROUNDS; round++) {
            JsonNode envelope = callChat(messages, tools, false);
            JsonNode msg = envelope.path("message");
            JsonNode toolCalls = msg.path("tool_calls");

            if (toolCalls.isArray() && !toolCalls.isEmpty()) {
                Map<String, Object> assistantMsg = new LinkedHashMap<>();
                assistantMsg.put("role", "assistant");
                assistantMsg.put("content", msg.path("content").asText(""));
                assistantMsg.put("tool_calls", mapper.convertValue(toolCalls, List.class));
                messages.add(assistantMsg);

                for (JsonNode tc : toolCalls) {
                    JsonNode fn = tc.path("function");
                    String name = fn.path("name").asText("");
                    JsonNode args = fn.path("arguments");
                    log.info("[UGUE][Ollama] round={} tool={} args={}", round + 1, name, args);
                    String result = toolExecutor.execute(studentId, name, args);
                    messages.add(Map.of("role", "tool", "content", result));
                }
                continue;
            }

            String content = msg.path("content").asText("");
            if (!content.isBlank()) {
                try {
                    return parseJsonContent(content);
                } catch (UiGenerationException ignored) {
                    // Ask model once to format its final answer strictly as JSON
                    messages.add(Map.of("role", "assistant", "content", content));
                    messages.add(Map.of("role", "user", "content",
                            "Output ONLY the valid JSON object matching schemaVersion \"1.0\" with no extra text."));
                    JsonNode formatted = callChat(messages, null, true);
                    return parseJsonContent(formatted.path("message").path("content").asText(""));
                }
            }
        }

        messages.add(Map.of("role", "user", "content",
                "Now output ONLY the final valid JSON object matching schemaVersion \"1.0\"."));
        JsonNode finalResp = callChat(messages, null, true);
        return parseJsonContent(finalResp.path("message").path("content").asText(""));
    }

    private JsonNode callChat(
            List<Map<String, Object>> messages,
            List<Map<String, Object>> tools,
            boolean forceJson) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("stream", false);
            body.put("messages", messages);
            if (tools != null && !tools.isEmpty()) {
                body.put("tools", tools);
            }
            if (forceJson) {
                body.put("format", "json");
            }

            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/chat"))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .build();

            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() / 100 != 2) {
                throw new UiGenerationException("Ollama returned HTTP " + response.statusCode());
            }
            return mapper.readTree(response.body());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new UiGenerationException("Ollama generation was interrupted.", ex);
        } catch (IOException ex) {
            throw new UiGenerationException("Failed to reach Ollama at " + baseUrl + ": " + ex.getMessage(), ex);
        }
    }

    private JsonNode parseJsonContent(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new UiGenerationException("Ollama returned an empty response.");
        }
        String cleaned = raw.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```[a-zA-Z]*\\s*", "").replaceFirst("\\s*```$", "").trim();
        }
        try {
            JsonNode node = mapper.readTree(cleaned);
            if (node == null || !node.isObject()) {
                throw new UiGenerationException("Model did not return a JSON object.");
            }
            return node;
        } catch (IOException ex) {
            throw new UiGenerationException("Model returned invalid JSON.", ex);
        }
    }
}
