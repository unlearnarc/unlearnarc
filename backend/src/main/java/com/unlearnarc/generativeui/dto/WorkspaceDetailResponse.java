package com.unlearnarc.generativeui.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDateTime;

public record WorkspaceDetailResponse(
        String id,
        String title,
        Integer currentVersion,
        String status,
        JsonNode specification,
        JsonNode state,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
