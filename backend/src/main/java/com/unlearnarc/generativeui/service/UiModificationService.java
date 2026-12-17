package com.unlearnarc.generativeui.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unlearnarc.generativeui.dto.StudentContext;
import com.unlearnarc.generativeui.dto.UiModificationRequest;
import com.unlearnarc.generativeui.dto.WorkspaceDetailResponse;
import com.unlearnarc.generativeui.model.GeneratedUi;
import com.unlearnarc.generativeui.provider.UiGenerationProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UiModificationService {

    private final UiPersistenceService persistenceService;
    private final UiContextService contextService;
    private final UiGenerationService generationService;
    private final UiValidationService validationService;
    private final UiGenerationProvider provider;
    private final ObjectMapper mapper;

    public WorkspaceDetailResponse modify(String uiId, String studentId, UiModificationRequest request) {
        GeneratedUi ui = persistenceService.getOwnedUi(uiId, studentId);
        WorkspaceDetailResponse current = persistenceService.getDetail(uiId, studentId);
        StudentContext ctx = contextService.getContext(studentId);

        String systemPrompt = generationService.buildSystemPrompt(ctx)
                + "\nMODIFICATION RULES:\n"
                + "- Preserve stable node IDs for unchanged components.\n"
                + "- Apply only the requested adjustments while keeping schemaVersion \"1.0\" valid.\n";

        String currentJson;
        try {
            currentJson = mapper.writeValueAsString(current.specification());
        } catch (Exception e) {
            currentJson = "{}";
        }

        String userPrompt = "CURRENT WORKSPACE JSON:\n" + currentJson
                + "\n\nMODIFICATION REQUEST:\n" + request.prompt();

        try {
            JsonNode updated = generationService.generateValidatedSpec(studentId, systemPrompt, userPrompt);
            String title = validationService.extractTitle(updated);
            return persistenceService.saveNewVersion(
                    ui, studentId, title, request.prompt(), provider.modelName(), updated);
        } catch (RuntimeException ex) {
            persistenceService.recordFailure(studentId, uiId, request.prompt(), provider.modelName());
            throw ex;
        }
    }
}
