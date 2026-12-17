package com.unlearnarc.enrollment.service;

import com.unlearnarc.course.repository.CourseRepository;
import com.unlearnarc.enrollment.dto.CourseProgressResponse;
import com.unlearnarc.enrollment.dto.CourseProgressResponse.TopicProgress;
import com.unlearnarc.enrollment.entity.TopicCompletion;
import com.unlearnarc.enrollment.repository.EnrolledCourseRepository;
import com.unlearnarc.enrollment.repository.TopicCompletionRepository;
import com.unlearnarc.quspool.entity.QuestionPool.ScopeType;
import com.unlearnarc.quspool.entity.TestResult;
import com.unlearnarc.quspool.repository.TestResultRepository;
import com.unlearnarc.topic.entity.Topic;
import com.unlearnarc.topic.repository.TopicRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class LearningProgressService {
    public static final int COMPLETION_THRESHOLD = 60;
    private final TestResultRepository results;
    private final TopicRepository topics;
    private final EnrolledCourseRepository enrollments;
    private final CourseRepository courses;
    private final TopicCompletionRepository topicCompletions;

    public LearningProgressService(
            TestResultRepository results,
            TopicRepository topics,
            EnrolledCourseRepository enrollments,
            CourseRepository courses) {
        this(results, topics, enrollments, courses, null);
    }

    @Autowired
    public LearningProgressService(
            TestResultRepository results,
            TopicRepository topics,
            EnrolledCourseRepository enrollments,
            CourseRepository courses,
            TopicCompletionRepository topicCompletions) {
        this.results = results;
        this.topics = topics;
        this.enrollments = enrollments;
        this.courses = courses;
        this.topicCompletions = topicCompletions;
    }

    public CourseProgressResponse forCourse(String userId, String courseId) {
        if (!courses.existsById(courseId)) throw new EntityNotFoundException("Course not found: " + courseId);
        return forCourses(userId, List.of(courseId)).get(courseId);
    }

    /** One learner-scoped history query, regardless of the number of roadmap courses. */
    public Map<String, CourseProgressResponse> forCourses(String userId, Collection<String> courseIds) {
        Map<String, Double> courseScores = new HashMap<>();
        Map<String, Double> topicScores = new HashMap<>();
        Set<String> enrolled = new HashSet<>();
        Set<String> manuallyCompletedTopics = new HashSet<>();
        if (userId != null && !userId.isBlank()) {
            enrollments.findByUserIdOrderByEnrolledAtDesc(userId).forEach(e -> enrolled.add(e.getCourseId()));
            if (topicCompletions != null) {
                topicCompletions.findByUserId(userId).forEach(tc -> manuallyCompletedTopics.add(tc.getTopicId()));
            }
            for (TestResult result : results.findForLearner(userId)) {
                // Use the earned/total ratio, not rounded display scores or pool pass settings.
                if (result.getTotalPoints() == null || result.getTotalPoints() <= 0 || result.getEarnedPoints() == null
                        || result.getEarnedPoints() < 0 || result.getEarnedPoints() > result.getTotalPoints()) continue;
                double score = result.getEarnedPoints() * 100.0 / result.getTotalPoints();
                if (result.getEntityType() == ScopeType.COURSE) courseScores.merge(result.getEntityId(), score, Math::max);
                if (result.getEntityType() == ScopeType.TOPIC) topicScores.merge(result.getEntityId(), score, Math::max);
            }
        }
        Map<String, CourseProgressResponse> progress = new HashMap<>();
        for (String courseId : new LinkedHashSet<>(courseIds)) {
            List<Topic> courseTopics = topics.findByCourseIdOrderByTopicOrder(courseId);
            List<TopicProgress> topicProgress = courseTopics.stream().map(topic -> {
                Double score = topicScores.get(topic.getId());
                boolean manual = manuallyCompletedTopics.contains(topic.getId());
                return new TopicProgress(topic.getId(), topic.getName(), qualifies(score) || manual, score, manual);
            }).toList();
            int done = (int) topicProgress.stream().filter(TopicProgress::completed).count();
            Double courseScore = courseScores.get(courseId);
            boolean completed = !courseTopics.isEmpty() && done == courseTopics.size();
            int percent = completed ? 100 : courseTopics.isEmpty() ? 0 : (int) Math.round(done * 100.0 / courseTopics.size());
            progress.put(courseId, new CourseProgressResponse(courseId, enrolled.contains(courseId), completed,
                    percent, courseTopics.size(), done, courseScore, topicProgress));
        }
        return progress;
    }

    @Transactional
    public void setTopicCompleted(String userId, String topicId, boolean completed) {
        if (!topics.existsById(topicId)) {
            throw new EntityNotFoundException("Topic not found: " + topicId);
        }
        if (topicCompletions == null) return;
        if (completed) {
            if (topicCompletions.findByUserIdAndTopicId(userId, topicId).isEmpty()) {
                topicCompletions.save(TopicCompletion.builder().userId(userId).topicId(topicId).build());
            }
        } else {
            topicCompletions.deleteByUserIdAndTopicId(userId, topicId);
        }
    }

    @Transactional
    public void setCourseTopicsCompleted(String userId, String courseId, boolean completed) {
        if (!courses.existsById(courseId)) {
            throw new EntityNotFoundException("Course not found: " + courseId);
        }
        if (topicCompletions == null) return;
        List<Topic> courseTopics = topics.findByCourseIdOrderByTopicOrder(courseId);
        if (courseTopics.isEmpty()) return;
        if (completed) {
            Set<String> existing = new HashSet<>();
            topicCompletions.findByUserId(userId).forEach(tc -> existing.add(tc.getTopicId()));
            List<TopicCompletion> toSave = courseTopics.stream()
                    .map(Topic::getId)
                    .filter(tid -> !existing.contains(tid))
                    .map(tid -> TopicCompletion.builder().userId(userId).topicId(tid).build())
                    .toList();
            if (!toSave.isEmpty()) {
                topicCompletions.saveAll(toSave);
            }
        } else {
            topicCompletions.deleteByUserIdAndTopicIdIn(
                    userId, courseTopics.stream().map(Topic::getId).toList());
        }
    }

    private boolean qualifies(Double score) {
        return score != null && score > COMPLETION_THRESHOLD;
    }
}
