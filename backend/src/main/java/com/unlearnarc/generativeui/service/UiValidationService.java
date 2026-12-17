package com.unlearnarc.generativeui.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.ValidationMessage;
import com.unlearnarc.generativeui.exception.InvalidUiSpecificationException;
import com.unlearnarc.generativeui.registry.ComponentRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UiValidationService {

    public static final int MAX_DEPTH = 8;
    public static final int MAX_NODES = 100;
    public static final int MAX_PAYLOAD_BYTES = 131_072; // 128 KB

    private final ComponentRegistry registry;
    private final ObjectMapper mapper;

    public void validate(JsonNode spec) {
        if (spec == null || !spec.isObject()) {
            throw new InvalidUiSpecificationException("Specification must be a JSON object.", List.of("root is not an object"));
        }

        try {
            byte[] raw = mapper.writeValueAsBytes(spec);
            if (raw.length > MAX_PAYLOAD_BYTES) {
                throw new InvalidUiSpecificationException(
                        "Specification exceeds size limit.",
                        List.of("Payload size " + raw.length + " exceeds " + MAX_PAYLOAD_BYTES + " bytes"));
            }
        } catch (InvalidUiSpecificationException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidUiSpecificationException("Failed to serialize specification.", List.of(e.getMessage()));
        }

        Set<ValidationMessage> schemaErrors = registry.getJsonSchema().validate(spec);
        List<String> violations = new ArrayList<>();
        for (ValidationMessage msg : schemaErrors) {
            violations.add(msg.getMessage());
        }

        JsonNode layout = spec.get("layout");
        if (layout != null && layout.isObject()) {
            Set<String> seenIds = new HashSet<>();
            int[] nodeCounter = {0};
            validateTree(layout, 1, seenIds, nodeCounter, violations);
        }

        if (!violations.isEmpty()) {
            throw new InvalidUiSpecificationException(
                    "Generated UI specification failed validation.",
                    violations);
        }
    }

    private void validateTree(
            JsonNode node,
            int depth,
            Set<String> seenIds,
            int[] nodeCounter,
            List<String> violations) {
        if (depth > MAX_DEPTH) {
            violations.add("Maximum tree depth (" + MAX_DEPTH + ") exceeded.");
            return;
        }
        nodeCounter[0]++;
        if (nodeCounter[0] > MAX_NODES) {
            violations.add("Maximum node count (" + MAX_NODES + ") exceeded.");
            return;
        }

        String id = node.path("id").asText("");
        if (!id.isEmpty() && !seenIds.add(id)) {
            violations.add("Duplicate node id: " + id);
        }

        String type = node.path("type").asText("");
        JsonNode props = node.path("props");
        if ("progress".equals(type) && props.isObject()) {
            double val = props.path("value").asDouble(0);
            double max = props.path("max").asDouble(100);
            if (val > max) {
                violations.add("Progress node '" + id + "' has value > max.");
            }
        }

        JsonNode children = node.path("children");
        if (children.isArray()) {
            for (JsonNode child : children) {
                validateTree(child, depth + 1, seenIds, nodeCounter, violations);
            }
        }
    }

    public String extractTitle(JsonNode spec) {
        String title = spec.path("title").asText("Untitled Workspace").trim();
        return title.isEmpty() ? "Untitled Workspace" : title.substring(0, Math.min(title.length(), 150));
    }
}
