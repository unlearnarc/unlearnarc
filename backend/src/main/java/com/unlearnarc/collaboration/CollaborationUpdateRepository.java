package com.unlearnarc.collaboration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;

public interface CollaborationUpdateRepository extends JpaRepository<CollaborationUpdate, String> {
    Page<CollaborationUpdate> findByIdeaIdOrderByCreatedAtDesc(String ideaId, Pageable pageable);
}
