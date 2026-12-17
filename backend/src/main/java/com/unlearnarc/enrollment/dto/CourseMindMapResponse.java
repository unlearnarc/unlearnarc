package com.unlearnarc.enrollment.dto;

import java.time.Instant;
import java.util.List;

public record CourseMindMapResponse(String courseId, String courseName, boolean completed,
                                    int completedTopics, int totalTopics, List<TopicNode> topics) {
    public record TopicNode(String topicId, String name, boolean completed,
                            Double lastScore, Instant lastAttemptAt) {}
}
