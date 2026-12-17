package com.unlearnarc.generativeui.registry;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class ComponentRegistry {

    private final JsonNode schemaNode;
    private final JsonSchema jsonSchema;
    private final List<String> allowedTypes;

    public ComponentRegistry(ObjectMapper mapper) throws IOException {
        ClassPathResource resource = new ClassPathResource("schemas/generative-ui-v1.schema.json");
        try (InputStream is = resource.getInputStream()) {
            this.schemaNode = mapper.readTree(is);
        }
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        this.jsonSchema = factory.getSchema(this.schemaNode);

        List<String> types = new ArrayList<>();
        JsonNode enumNode = this.schemaNode.path("$defs").path("node").path("properties").path("type").path("enum");
        if (enumNode.isArray()) {
            enumNode.forEach(item -> types.add(item.asText()));
        }
        this.allowedTypes = List.copyOf(types);
    }

    public JsonNode getSchemaNode() {
        return schemaNode;
    }

    public JsonSchema getJsonSchema() {
        return jsonSchema;
    }

    public List<String> getAllowedTypes() {
        return allowedTypes;
    }

    public String describeCatalogue() {
        return """
                Allowed component types: %s
                - container: { title?, padding?: none|sm|md|lg, gap?: sm|md|lg, variant?: default|highlight|subtle }
                - grid: { columns?: 1..4, gap?: sm|md|lg }
                - stack: { direction?: vertical|horizontal, gap?: sm|md|lg }
                - tabs: { defaultTab?, tabs: [{ id, label }] }
                - study-plan: { title, days: [{ day, title, durationMinutes, focus?, completed? }] }
                - lesson-card: { title, description, duration, level?: BEGINNER|INTERMEDIATE|ADVANCED, resourceRef?, actionId? }
                - flashcard: { front, back, hint? }
                - topic-card: { title, summary?, status?: pending|in_progress|completed, actionId? }
                - quiz: { title?, actionId?, questions: [{ id, question, options: string[], correctIndex, explanation? }] }
                - mcq: { question, options: string[], correctIndex, explanation? }
                - progress: { label, value, max, variant?: default|compact|circular } (value <= max)
                - streak-card: { streak, label, bestStreak? }
                - activity-chart: { title?, chartType?: bar|line, data: [{ label, value }] }
                - task-list: { title, tasks: [{ id, label, completed?, actionId? }] }
                - timer: { label?, durationMinutes }
                - markdown: { content }
                - code-block: { title?, language, code }
                - video-card: { title, description?, videoId }
                """.formatted(String.join(", ", allowedTypes));
    }
}
