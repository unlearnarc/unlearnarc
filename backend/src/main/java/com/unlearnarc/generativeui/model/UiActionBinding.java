package com.unlearnarc.generativeui.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "generated_ui_actions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"ui_id", "action_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UiActionBinding {

    @Id
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "VARCHAR(36)")
    @Builder.Default
    private String id = UUID.randomUUID().toString();

    @Column(name = "ui_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private String uiId;

    @Column(name = "student_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private String studentId;

    @Column(name = "action_id", nullable = false, length = 80)
    private String actionId;

    @Column(name = "action_type", nullable = false, length = 40)
    private String actionType;

    @Column(name = "target_id", length = 80)
    private String targetId;

    @Column(name = "executed_at")
    private LocalDateTime executedAt;
}
