package com.unlearnarc.generativeui.registry;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.unlearnarc.enrollment.service.EnrollmentService;
import com.unlearnarc.enrollment.service.LearningProgressService;
import com.unlearnarc.generativeui.model.GeneratedUiState;
import com.unlearnarc.generativeui.model.UiActionBinding;
import com.unlearnarc.generativeui.repository.GeneratedUiStateRepository;
import com.unlearnarc.generativeui.repository.UiActionBindingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Component
@RequiredArgsConstructor
public class ActionRegistry {

    private static final Set<String> ACTIONABLE_TYPES = Set.of("lesson-card", "topic-card", "quiz");

    private final UiActionBindingRepository actionBindings;
    private final GeneratedUiStateRepository stateRepo;
    private final LearningProgressService learningProgressService;
    private final EnrollmentService enrollmentService;
    private final ObjectMapper mapper;

    /**
     * Walks the validated specification and replaces/issues server-side actionIds
     * so clients can only invoke server-authorized actions backed by real UnlearnArc records.
     */
    @Transactional
    public void bindActions(String uiId, String studentId, JsonNode spec) {
        actionBindings.deleteByUiId(uiId);
        List<UiActionBinding> toSave = new ArrayList<>();
        collectAndBind(uiId, studentId, spec.path("layout"), toSave);
        if (!toSave.isEmpty()) {
            actionBindings.saveAll(toSave);
        }
    }

    private void collectAndBind(String uiId, String studentId, JsonNode node, List<UiActionBinding> out) {
        if (node == null || !node.isObject()) return;
        String type = node.path("type").asText("");
        JsonNode propsNode = node.path("props");
        if (propsNode instanceof ObjectNode props) {
            if (ACTIONABLE_TYPES.contains(type) && (props.hasNonNull("actionId") || props.hasNonNull("resourceRef"))) {
                String actionId = "act_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
                props.put("actionId", actionId);
                String target = props.path("resourceRef").asText(node.path("id").asText(""));
                out.add(UiActionBinding.builder()
                        .uiId(uiId)
                        .studentId(studentId)
                        .actionId(actionId)
                        .actionType("COMPLETE_" + type.toUpperCase().replace('-', '_'))
                        .targetId(target)
                        .build());
            } else if ("task-list".equals(type) && props.path("tasks").isArray()) {
                for (JsonNode task : props.path("tasks")) {
                    if (task instanceof ObjectNode taskObj) {
                        String actionId = "act_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
                        taskObj.put("actionId", actionId);
                        out.add(UiActionBinding.builder()
                                .uiId(uiId)
                                .studentId(studentId)
                                .actionId(actionId)
                                .actionType("COMPLETE_TASK")
                                .targetId(taskObj.path("id").asText(""))
                                .build());
                    }
                }
            }
        }
        JsonNode children = node.path("children");
        if (children.isArray()) {
            for (JsonNode child : children) {
                collectAndBind(uiId, studentId, child, out);
            }
        }
    }

    /** Executes a server-bound action idempotently and syncs real UnlearnArc learning records. */
    @Transactional
    public void execute(String uiId, String studentId, String actionId) {
        UiActionBinding binding = actionBindings.findByUiIdAndActionId(uiId, actionId)
                .orElseThrow(() -> new IllegalArgumentException("Action not found: " + actionId));

        if (!binding.getStudentId().equals(studentId)) {
            throw new org.springframework.security.access.AccessDeniedException("Not authorized for this action");
        }

        if (binding.getExecutedAt() != null) {
            return; // Idempotent: already executed
        }

        syncRealBackendRecord(studentId, binding.getTargetId());

        binding.setExecutedAt(LocalDateTime.now());
        actionBindings.save(binding);

        GeneratedUiState uiState = stateRepo.findByUiIdAndStudentId(uiId, studentId)
                .orElseGet(() -> GeneratedUiState.builder().uiId(uiId).studentId(studentId).state("{}").build());

        try {
            JsonNode root = mapper.readTree(uiState.getState());
            ObjectNode obj = root instanceof ObjectNode o ? o : mapper.createObjectNode();
            ObjectNode completed = obj.has("completedActions") && obj.get("completedActions") instanceof ObjectNode c
                    ? c
                    : mapper.createObjectNode();
            completed.put(actionId, true);
            obj.set("completedActions", completed);
            uiState.setState(mapper.writeValueAsString(obj));
            stateRepo.save(uiState);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to update workspace state", e);
        }
    }

    private void syncRealBackendRecord(String studentId, String targetId) {
        if (targetId == null || targetId.isBlank()) return;
        try {
            if (targetId.startsWith("topic:")) {
                String topicId = targetId.substring("topic:".length()).trim();
                if (!topicId.isEmpty()) {
                    learningProgressService.setTopicCompleted(studentId, topicId, true);
                }
            } else if (targetId.startsWith("course:")) {
                String courseId = targetId.substring("course:".length()).trim();
                if (!courseId.isEmpty()) {
                    enrollmentService.enroll(studentId, courseId);
                }
            }
        } catch (RuntimeException ignored) {
            // If targetId is not a persisted catalog entity, keep workspace state only
        }
    }
}
