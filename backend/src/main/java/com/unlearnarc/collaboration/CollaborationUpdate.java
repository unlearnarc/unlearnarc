package com.unlearnarc.collaboration;

import com.unlearnarc.common.UuidEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity @Table(name = "collaboration_update", indexes = @Index(name = "idx_collab_update_idea", columnList = "ideaId,createdAt"))
@Getter @Setter
public class CollaborationUpdate extends UuidEntity {
    @Column(nullable = false, length = 36) private String ideaId;
    @Column(nullable = false, length = 36) private String authorId;
    @Column(nullable = false, length = 3000) private String body;
    @Column(length = 1000) private String link;
    @Column(nullable = false) private Instant createdAt = Instant.now();
}
