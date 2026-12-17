package com.unlearnarc.generativeui.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "generated_ui_state",
        uniqueConstraints = @UniqueConstraint(columnNames = {"ui_id", "student_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GeneratedUiState {

    @Id
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "VARCHAR(36)")
    @Builder.Default
    private String id = UUID.randomUUID().toString();

    @Column(name = "ui_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private String uiId;

    @Column(name = "student_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private String studentId;

    @Column(name = "state", nullable = false, columnDefinition = "JSON")
    @Builder.Default
    private String state = "{}";

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
