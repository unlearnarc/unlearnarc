package com.unlearnarc.generativeui.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateUiRequest(
        @NotBlank(message = "Prompt must not be blank")
        @Size(max = 1000, message = "Prompt must be at most 1000 characters")
        String prompt,
        String workspaceId,
        String conversationId
) {}
