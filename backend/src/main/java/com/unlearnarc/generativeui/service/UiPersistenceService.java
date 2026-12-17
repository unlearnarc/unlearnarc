package com.unlearnarc.generativeui.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unlearnarc.generativeui.dto.WorkspaceDetailResponse;
import com.unlearnarc.generativeui.dto.WorkspaceSummaryResponse;
import com.unlearnarc.generativeui.model.GeneratedUi;
import com.unlearnarc.generativeui.model.GeneratedUiState;
import com.unlearnarc.generativeui.model.GeneratedUiVersion;
import com.unlearnarc.generativeui.model.UiGenerationHistory;
import com.unlearnarc.generativeui.registry.ActionRegistry;
import com.unlearnarc.generativeui.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UiPersistenceService {

    private final GeneratedUiRepository uiRepo;
    private final GeneratedUiVersionRepository versionRepo;
    private final GeneratedUiStateRepository stateRepo;
    private final UiGenerationHistoryRepository historyRepo;
    private final UiActionBindingRepository actionRepo;
    private final ActionRegistry actionRegistry;
    private final ObjectMapper mapper;

    @Transactional
    public WorkspaceDetailResponse saveNew(
            String studentId,
            String title,
            String prompt,
            String model,
            JsonNode spec) {
        GeneratedUi ui = uiRepo.save(GeneratedUi.builder()
                .studentId(studentId)
                .title(title)
                .currentVersion(1)
                .status("ACTIVE")
                .build());

        actionRegistry.bindActions(ui.getId(), studentId, spec);

        String specJson = toJson(spec);
        versionRepo.save(GeneratedUiVersion.builder()
                .uiId(ui.getId())
                .version(1)
                .schemaVersion(spec.path("schemaVersion").asText("1.0"))
                .specification(specJson)
                .build());

        GeneratedUiState state = stateRepo.save(GeneratedUiState.builder()
                .uiId(ui.getId())
                .studentId(studentId)
                .state("{}")
                .build());

        historyRepo.save(UiGenerationHistory.builder()
                .uiId(ui.getId())
                .studentId(studentId)
                .prompt(prompt)
                .model(model)
                .status("SUCCESS")
                .build());

        return toDetail(ui, spec, parseJson(state.getState()));
    }

    @Transactional
    public WorkspaceDetailResponse saveNewVersion(
            GeneratedUi ui,
            String studentId,
            String title,
            String prompt,
            String model,
            JsonNode spec) {
        int nextVersion = ui.getCurrentVersion() + 1;
        ui.setCurrentVersion(nextVersion);
        ui.setTitle(title);
        final GeneratedUi savedUi = uiRepo.save(ui);

        actionRegistry.bindActions(savedUi.getId(), studentId, spec);

        versionRepo.save(GeneratedUiVersion.builder()
                .uiId(savedUi.getId())
                .version(nextVersion)
                .schemaVersion(spec.path("schemaVersion").asText("1.0"))
                .specification(toJson(spec))
                .build());

        historyRepo.save(UiGenerationHistory.builder()
                .uiId(savedUi.getId())
                .studentId(studentId)
                .prompt(prompt)
                .model(model)
                .status("MODIFIED")
                .build());

        GeneratedUiState state = stateRepo.findByUiIdAndStudentId(savedUi.getId(), studentId)
                .orElseGet(() -> GeneratedUiState.builder().uiId(savedUi.getId()).studentId(studentId).state("{}").build());

        return toDetail(savedUi, spec, parseJson(state.getState()));
    }

    @Transactional
    public void recordFailure(String studentId, String uiId, String prompt, String model) {
        historyRepo.save(UiGenerationHistory.builder()
                .uiId(uiId)
                .studentId(studentId)
                .prompt(prompt)
                .model(model)
                .status("FAILED")
                .build());
    }

    @Transactional(readOnly = true)
    public List<WorkspaceSummaryResponse> listForStudent(String studentId) {
        return uiRepo.findByStudentIdOrderByUpdatedAtDesc(studentId).stream()
                .map(ui -> new WorkspaceSummaryResponse(
                        ui.getId(), ui.getTitle(), ui.getCurrentVersion(),
                        ui.getStatus(), ui.getCreatedAt(), ui.getUpdatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkspaceDetailResponse getDetail(String uiId, String studentId) {
        GeneratedUi ui = getOwnedUi(uiId, studentId);
        GeneratedUiVersion ver = versionRepo.findByUiIdAndVersion(ui.getId(), ui.getCurrentVersion())
                .orElseThrow(() -> new EntityNotFoundException("Workspace version not found"));
        GeneratedUiState state = stateRepo.findByUiIdAndStudentId(ui.getId(), studentId)
                .orElseGet(() -> GeneratedUiState.builder().state("{}").build());
        return toDetail(ui, parseJson(ver.getSpecification()), parseJson(state.getState()));
    }

    @Transactional(readOnly = true)
    public GeneratedUi getOwnedUi(String uiId, String studentId) {
        return uiRepo.findByIdAndStudentId(uiId, studentId)
                .orElseThrow(() -> new EntityNotFoundException("Workspace not found: " + uiId));
    }

    @Transactional
    public void deleteWorkspace(String uiId, String studentId) {
        GeneratedUi ui = getOwnedUi(uiId, studentId);
        actionRepo.deleteByUiId(ui.getId());
        stateRepo.deleteByUiId(ui.getId());
        versionRepo.deleteByUiId(ui.getId());
        uiRepo.delete(ui);
    }

    private WorkspaceDetailResponse toDetail(GeneratedUi ui, JsonNode spec, JsonNode state) {
        return new WorkspaceDetailResponse(
                ui.getId(), ui.getTitle(), ui.getCurrentVersion(),
                ui.getStatus(), spec, state, ui.getCreatedAt(), ui.getUpdatedAt());
    }

    private String toJson(JsonNode node) {
        try {
            return mapper.writeValueAsString(node);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize JSON", e);
        }
    }

    private JsonNode parseJson(String raw) {
        try {
            return mapper.readTree(raw == null ? "{}" : raw);
        } catch (Exception e) {
            return mapper.createObjectNode();
        }
    }
}
