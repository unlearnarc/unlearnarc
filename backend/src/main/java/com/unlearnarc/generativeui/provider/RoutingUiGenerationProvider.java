package com.unlearnarc.generativeui.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.unlearnarc.generativeui.registry.UiToolExecutor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class RoutingUiGenerationProvider implements UiGenerationProvider {

    private final UiGenerationProvider active;

    public RoutingUiGenerationProvider(
            OllamaProvider ollamaProvider,
            OpenAiProvider openAiProvider,
            @Value("${app.generative-ui.provider:ollama}") String providerName) {
        this.active = "openai".equalsIgnoreCase(providerName) ? openAiProvider : ollamaProvider;
    }

    @Override
    public String providerName() {
        return active.providerName();
    }

    @Override
    public String modelName() {
        return active.modelName();
    }

    @Override
    public JsonNode generate(String systemPrompt, String userPrompt, JsonNode jsonSchema) {
        return active.generate(systemPrompt, userPrompt, jsonSchema);
    }

    @Override
    public JsonNode generateWithTools(
            String systemPrompt,
            String userPrompt,
            JsonNode jsonSchema,
            String studentId,
            UiToolExecutor toolExecutor) {
        return active.generateWithTools(systemPrompt, userPrompt, jsonSchema, studentId, toolExecutor);
    }
}
