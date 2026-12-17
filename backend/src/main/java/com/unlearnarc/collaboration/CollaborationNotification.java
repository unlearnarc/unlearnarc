package com.unlearnarc.collaboration;

import com.unlearnarc.common.UuidEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity @Table(name = "collaboration_notification", indexes = @Index(name = "idx_collab_notification_user", columnList = "userId,createdAt"))
@Getter @Setter
public class CollaborationNotification extends UuidEntity {
    @Column(nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 36) private String ideaId;
    @Column(nullable = false, length = 200) private String message;
    @Column(nullable = false) private boolean seen;
    @Column(nullable = false) private Instant createdAt = Instant.now();
}
