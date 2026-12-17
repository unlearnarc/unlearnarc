package com.unlearnarc.enrollment.repository;

import com.unlearnarc.enrollment.entity.TopicCompletion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TopicCompletionRepository extends JpaRepository<TopicCompletion, String> {
    List<TopicCompletion> findByUserId(String userId);
    Optional<TopicCompletion> findByUserIdAndTopicId(String userId, String topicId);
    void deleteByUserIdAndTopicId(String userId, String topicId);
    void deleteByUserIdAndTopicIdIn(String userId, List<String> topicIds);
}
