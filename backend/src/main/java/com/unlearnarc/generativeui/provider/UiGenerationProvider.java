package com.unlearnarc.generativeui.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.unlearnarc.generativeui.registry.UiToolExecutor;

public interface UiGenerationProvider {
    String providerName();
    String modelName();
    JsonNode generate(String systemPrompt, String userPrompt, JsonNode jsonSchema);

    default JsonNode generateWithTools(
            String systemPrompt,
            String userPrompt,
            JsonNode jsonSchema,
            String studentId,
            UiToolExecutor toolExecutor) {
        return generate(systemPrompt, userPrompt, jsonSchema);
    }
}
