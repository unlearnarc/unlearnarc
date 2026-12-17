package com.unlearnarc.collaboration;

import com.unlearnarc.common.UuidEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity @Table(name = "collaboration_idea", indexes = @Index(name = "idx_collab_idea_created", columnList = "createdAt"))
@Getter @Setter
public class CollaborationIdea extends UuidEntity {
    @Column(nullable = false, length = 36) private String ownerId;
    @Column(nullable = false, length = 120) private String title;
    @Column(nullable = false, length = 5000) private String description;
    @Column(nullable = false, length = 20) private String goal;
    @Column(nullable = false, length = 20) private String status = "OPEN";
    @Column(nullable = false) private Instant createdAt = Instant.now();
    @ElementCollection
    @CollectionTable(name = "collaboration_idea_skill", joinColumns = @JoinColumn(name = "idea_id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {"idea_id", "skill_id"}))
    @Column(name = "skill_id", nullable = false, length = 36) private Set<String> skillIds = new HashSet<>();
}
