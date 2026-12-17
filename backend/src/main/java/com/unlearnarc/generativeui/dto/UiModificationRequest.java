package com.unlearnarc.generativeui.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UiModificationRequest(
        @NotBlank(message = "Modification prompt must not be blank")
        @Size(max = 1000, message = "Modification prompt must be at most 1000 characters")
        String prompt
) {}
