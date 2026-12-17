package com.unlearnarc.generativeui;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.unlearnarc.generativeui.exception.InvalidUiSpecificationException;
import com.unlearnarc.generativeui.registry.ComponentRegistry;
import com.unlearnarc.generativeui.service.UiValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UiValidationServiceTest {

    private ObjectMapper mapper;
    private UiValidationService validationService;

    @BeforeEach
    void setUp() throws Exception {
        mapper = new ObjectMapper();
        ComponentRegistry registry = new ComponentRegistry(mapper);
        validationService = new UiValidationService(registry, mapper);
    }

    @Test
    void acceptsValidWorkspaceSpec() throws Exception {
        String json = """
                {
                  "schemaVersion": "1.0",
                  "title": "Java Multithreading Plan",
                  "description": "7-day plan",
                  "layout": {
                    "id": "root-1",
                    "type": "stack",
                    "props": { "direction": "vertical", "gap": "md" },
                    "children": [
                      {
                        "id": "prog-1",
                        "type": "progress",
                        "props": { "label": "Weekly", "value": 40, "max": 100 },
                        "children": []
                      }
                    ]
                  }
                }
                """;
        assertThatNoException().isThrownBy(() -> validationService.validate(mapper.readTree(json)));
    }

    @Test
    void rejectsUnknownComponentType() throws Exception {
        String json = """
                {
                  "schemaVersion": "1.0",
                  "title": "Bad",
                  "layout": { "id": "n1", "type": "raw-html", "props": {}, "children": [] }
                }
                """;
        assertThatThrownBy(() -> validationService.validate(mapper.readTree(json)))
                .isInstanceOf(InvalidUiSpecificationException.class);
    }

    @Test
    void rejectsProgressValueAboveMax() throws Exception {
        String json = """
                {
                  "schemaVersion": "1.0",
                  "title": "Bad Progress",
                  "layout": {
                    "id": "p1",
                    "type": "progress",
                    "props": { "label": "Weekly", "value": 150, "max": 100 },
                    "children": []
                  }
                }
                """;
        assertThatThrownBy(() -> validationService.validate(mapper.readTree(json)))
                .isInstanceOf(InvalidUiSpecificationException.class);
    }

    @Test
    void rejectsDepthGreaterThanMax() throws Exception {
        ObjectNode leaf = mapper.createObjectNode();
        leaf.put("id", "leaf");
        leaf.put("type", "markdown");
        leaf.set("props", mapper.createObjectNode().put("content", "hi"));
        leaf.set("children", mapper.createArrayNode());

        ObjectNode current = leaf;
        for (int i = 0; i < 9; i++) {
            ObjectNode parent = mapper.createObjectNode();
            parent.put("id", "c-" + i);
            parent.put("type", "container");
            parent.set("props", mapper.createObjectNode());
            parent.set("children", mapper.createArrayNode().add(current));
            current = parent;
        }
        ObjectNode root = mapper.createObjectNode();
        root.put("schemaVersion", "1.0");
        root.put("title", "Too Deep");
        root.set("layout", current);

        assertThatThrownBy(() -> validationService.validate(root))
                .isInstanceOf(InvalidUiSpecificationException.class);
    }
}
