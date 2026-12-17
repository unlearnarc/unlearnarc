package com.unlearnarc.collaboration;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

/** Only explicitly declared skills are used for matching; enrollment is not proof of skill. */
@Entity @Table(name = "collaboration_profile") @Getter @Setter
public class CollaborationProfile {
    @Id @Column(length = 36) private String userId;
    @Column(nullable = false) private boolean available;
    @ElementCollection
    @CollectionTable(name = "collaboration_profile_skill", joinColumns = @JoinColumn(name = "user_id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "skill_id"}),
        indexes = @Index(name = "idx_collab_profile_skill", columnList = "skill_id"))
    @Column(name = "skill_id", length = 36, nullable = false)
    private Set<String> skillIds = new HashSet<>();
}
