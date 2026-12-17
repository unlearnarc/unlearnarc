package com.unlearnarc.generativeui.controller;

import com.unlearnarc.common.ApiResponse;
import com.unlearnarc.generativeui.dto.GenerateUiRequest;
import com.unlearnarc.generativeui.dto.UiModificationRequest;
import com.unlearnarc.generativeui.dto.WorkspaceDetailResponse;
import com.unlearnarc.generativeui.dto.WorkspaceSummaryResponse;
import com.unlearnarc.generativeui.exception.InvalidUiSpecificationException;
import com.unlearnarc.generativeui.exception.UiGenerationException;
import com.unlearnarc.generativeui.registry.ActionRegistry;
import com.unlearnarc.generativeui.service.UiGenerationService;
import com.unlearnarc.generativeui.service.UiModificationService;
import com.unlearnarc.generativeui.service.UiPersistenceService;
import com.unlearnarc.user.entity.User;
import com.unlearnarc.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/generative-ui")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER','ADMIN')")
public class GenerativeUiController {

    private final UiGenerationService generationService;
    private final UiModificationService modificationService;
    private final UiPersistenceService persistenceService;
    private final ActionRegistry actionRegistry;
    private final UserRepository userRepo;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<WorkspaceDetailResponse>> generate(
            @Valid @RequestBody GenerateUiRequest request,
            Authentication auth) {
        String studentId = currentUserId(auth);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(generationService.generate(studentId, request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkspaceSummaryResponse>>> list(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(
                persistenceService.listForStudent(currentUserId(auth)), "Workspaces fetched"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkspaceDetailResponse>> getById(
            @PathVariable String id,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(
                persistenceService.getDetail(id, currentUserId(auth)), "Workspace fetched"));
    }

    @PostMapping("/{id}/modify")
    public ResponseEntity<ApiResponse<WorkspaceDetailResponse>> modify(
            @PathVariable String id,
            @Valid @RequestBody UiModificationRequest request,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(
                modificationService.modify(id, currentUserId(auth), request), "Workspace modified"));
    }

    @PostMapping("/{id}/actions/{actionId}")
    public ResponseEntity<ApiResponse<WorkspaceDetailResponse>> executeAction(
            @PathVariable String id,
            @PathVariable String actionId,
            Authentication auth) {
        String studentId = currentUserId(auth);
        persistenceService.getOwnedUi(id, studentId);
        actionRegistry.execute(id, studentId, actionId);
        return ResponseEntity.ok(ApiResponse.ok(
                persistenceService.getDetail(id, studentId), "Action executed"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id, Authentication auth) {
        persistenceService.deleteWorkspace(id, currentUserId(auth));
        return ResponseEntity.ok(ApiResponse.deleted());
    }

    @ExceptionHandler(InvalidUiSpecificationException.class)
    public ResponseEntity<ApiResponse<List<String>>> handleInvalidSpec(InvalidUiSpecificationException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(UiGenerationException.class)
    public ResponseEntity<ApiResponse<Void>> handleGenError(UiGenerationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(ApiResponse.error(ex.getMessage()));
    }

    private String currentUserId(Authentication auth) {
        if (auth == null) throw new EntityNotFoundException("Unauthenticated");
        String email = auth.getName();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + email));
        return user.getId();
    }
}
