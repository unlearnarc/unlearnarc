package com.unlearnarc.generativeui.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ui_generation_history", indexes = {
        @Index(name = "idx_ui_history_student", columnList = "student_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UiGenerationHistory {

    @Id
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "VARCHAR(36)")
    @Builder.Default
    private String id = UUID.randomUUID().toString();

    @Column(name = "ui_id", columnDefinition = "VARCHAR(36)")
    private String uiId;

    @Column(name = "student_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private String studentId;

    @Column(name = "prompt", nullable = false, columnDefinition = "TEXT")
    private String prompt;

    @Column(name = "model", nullable = false, length = 80)
    private String model;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "token_usage", columnDefinition = "JSON")
    private String tokenUsage;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
