package com.unlearnarc.collaboration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
import java.util.Optional;

public interface CollaborationNotificationRepository extends JpaRepository<CollaborationNotification, String> {
    Page<CollaborationNotification> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
    long countByUserIdAndSeenFalse(String userId);
    Optional<CollaborationNotification> findByIdAndUserId(String id, String userId);
}
