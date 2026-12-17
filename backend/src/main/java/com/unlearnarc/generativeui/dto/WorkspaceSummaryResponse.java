package com.unlearnarc.generativeui.dto;

import java.time.LocalDateTime;

public record WorkspaceSummaryResponse(
        String id,
        String title,
        Integer currentVersion,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
