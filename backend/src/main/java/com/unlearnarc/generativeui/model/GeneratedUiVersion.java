package com.unlearnarc.generativeui.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "generated_ui_versions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"ui_id", "version"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GeneratedUiVersion {

    @Id
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "VARCHAR(36)")
    @Builder.Default
    private String id = UUID.randomUUID().toString();

    @Column(name = "ui_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private String uiId;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "schema_version", nullable = false, length = 20)
    private String schemaVersion;

    @Column(name = "specification", nullable = false, columnDefinition = "JSON")
    private String specification;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
