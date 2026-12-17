package com.unlearnarc.collaboration;

import com.unlearnarc.common.UuidEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity @Table(name = "collaboration_member", uniqueConstraints = @UniqueConstraint(columnNames = {"ideaId", "userId"}))
@Getter @Setter
public class CollaborationMember extends UuidEntity {
    @Column(nullable = false, length = 36) private String ideaId;
    @Column(nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 20) private String status = "REQUESTED";
    @Column(nullable = false, length = 1000) private String message;
    @Column(nullable = false) private Instant createdAt = Instant.now();
}
