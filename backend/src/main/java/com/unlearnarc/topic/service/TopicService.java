package com.unlearnarc.topic.service;

import com.unlearnarc.course.entity.Course;
import com.unlearnarc.course.repository.CourseRepository;
import com.unlearnarc.topic.dto.TopicRequest;
import com.unlearnarc.topic.dto.TopicResponse;
import com.unlearnarc.topic.entity.Topic;
import com.unlearnarc.topic.mapper.TopicMapper;
import com.unlearnarc.topic.repository.TopicRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TopicService {

    private final TopicRepository topicRepository;
    private final CourseRepository courseRepository;
    private final TopicMapper topicMapper;

    public TopicResponse create(TopicRequest request) {
        if (!courseRepository.existsById(request.getCourseId())) {
            throw new EntityNotFoundException("Course not found: " + request.getCourseId());
        }
        if (topicRepository.existsByNameAndCourseId(request.getName(), request.getCourseId())) {
            throw new IllegalArgumentException("Topic already exists in this course: " + request.getName());
        }
        Topic topic = topicMapper.toEntity(request);
        Topic saved = topicRepository.save(topic);
        syncCourseAggregates(saved.getCourseId());
        return topicMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TopicResponse> findAll() {
        return topicRepository.findAll().stream()
                .map(topicMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TopicResponse> findByCourseId(String courseId) {
        return topicRepository.findByCourseIdOrderByTopicOrder(courseId).stream()
                .map(topicMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TopicResponse findById(String id) {
        return topicMapper.toResponse(getOrThrow(id));
    }

    public TopicResponse update(String id, TopicRequest request) {
        Topic topic = getOrThrow(id);
        String previousCourseId = topic.getCourseId();
        if (!courseRepository.existsById(request.getCourseId())) {
            throw new EntityNotFoundException("Course not found: " + request.getCourseId());
        }
        topicMapper.updateEntity(request, topic);
        Topic saved = topicRepository.save(topic);
        syncCourseAggregates(saved.getCourseId());
        if (previousCourseId != null && !previousCourseId.equals(saved.getCourseId())) {
            syncCourseAggregates(previousCourseId);
        }
        return topicMapper.toResponse(saved);
    }

    public void delete(String id) {
        Topic topic = getOrThrow(id);
        String courseId = topic.getCourseId();
        topicRepository.deleteById(id);
        syncCourseAggregates(courseId);
    }

    private void syncCourseAggregates(String courseId) {
        if (courseId == null || courseId.isBlank()) return;
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) return;
        List<Topic> courseTopics = topicRepository.findByCourseIdOrderByTopicOrder(courseId);
        long totalSeconds = courseTopics.stream()
                .mapToLong(t -> t.getTime() == null ? 0L : t.getTime().toSecondOfDay())
                .sum();
        course.setTotalTime(LocalTime.ofSecondOfDay(Math.min(totalSeconds, 86_399L)));
        course.setTopicsCount(courseTopics.size());
        courseRepository.save(course);
    }

    private Topic getOrThrow(String id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Topic not found: " + id));
    }
}
