package com.unlearnarc.user.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "learning_day", uniqueConstraints = @UniqueConstraint(name = "uq_learning_day", columnNames = {"user_id", "learning_date"}))
@Getter @Setter @NoArgsConstructor
public class LearningDay {
    @Id @Column(length = 36) private String id = UUID.randomUUID().toString();
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "learning_date", nullable = false) private LocalDate learningDate;
    @Column(name = "rest_day", nullable = false) private boolean restDay;
    @Column(nullable = false, length = 500) private String reflection;
}
