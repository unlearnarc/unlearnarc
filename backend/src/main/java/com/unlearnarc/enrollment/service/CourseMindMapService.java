package com.unlearnarc.enrollment.service;

import com.unlearnarc.enrollment.dto.CourseMindMapResponse;
import com.unlearnarc.enrollment.dto.CourseMindMapResponse.TopicNode;
import com.unlearnarc.enrollment.repository.CourseMindMapRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseMindMapService {
    private final CourseMindMapRepository repository;

    public CourseMindMapResponse generate(String email, String courseId) {
        var rows = repository.load(email, courseId);
        if (rows.isEmpty()) throw new EntityNotFoundException("Enrolled course not found");
        var topics = rows.stream().filter(row -> row.getTopicId() != null)
                .map(row -> new TopicNode(row.getTopicId(), row.getTopicName(),
                        row.getBestScore() != null && row.getBestScore() > LearningProgressService.COMPLETION_THRESHOLD,
                        row.getLastScore(), row.lastAttemptInstant())).toList();
        int done = (int) topics.stream().filter(TopicNode::completed).count();
        return new CourseMindMapResponse(rows.getFirst().getCourseId(), rows.getFirst().getCourseName(),
                !topics.isEmpty() && done == topics.size(), done, topics.size(), topics);
    }
}
