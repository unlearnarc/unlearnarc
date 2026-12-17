package com.unlearnarc.collaboration;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface CollaborationIdeaRepository extends JpaRepository<CollaborationIdea, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from CollaborationIdea i where i.id = :id")
    Optional<CollaborationIdea> lock(String id);
    @Query("select i from CollaborationIdea i where (:status = '' or i.status = :status) and (:skill = '' or :skill member of i.skillIds) and (:mine = false or i.ownerId = :userId or exists (select m.id from CollaborationMember m where m.ideaId = i.id and m.userId = :userId and m.status = 'ACCEPTED')) order by i.createdAt desc, i.id")
    Page<CollaborationIdea> browse(String userId, String status, String skill, boolean mine, Pageable pageable);
}
