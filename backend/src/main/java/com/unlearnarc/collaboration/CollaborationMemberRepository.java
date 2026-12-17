package com.unlearnarc.collaboration;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CollaborationMemberRepository extends JpaRepository<CollaborationMember, String> {
    Optional<CollaborationMember> findByIdeaIdAndUserId(String ideaId, String userId);
    List<CollaborationMember> findByIdeaIdOrderByCreatedAtAsc(String ideaId);
}
