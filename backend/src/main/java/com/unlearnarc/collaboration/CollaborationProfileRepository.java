package com.unlearnarc.collaboration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Set;

public interface CollaborationProfileRepository extends JpaRepository<CollaborationProfile, String> {
    @Query("select distinct p.userId from CollaborationProfile p join p.skillIds s, User u where p.available = true and s in :skills and u.id = p.userId and u.isActive = true and p.userId <> :ownerId")
    List<String> matchingUsers(Set<String> skills, String ownerId);
}
