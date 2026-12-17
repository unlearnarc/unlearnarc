package com.unlearnarc.enrollment;

import com.unlearnarc.course.entity.Course;
import com.unlearnarc.course.repository.CourseRepository;
import com.unlearnarc.enrollment.entity.EnrolledCourse;
import com.unlearnarc.enrollment.repository.EnrolledCourseRepository;
import com.unlearnarc.enrollment.service.CourseMindMapService;
import com.unlearnarc.quspool.entity.*;
import com.unlearnarc.quspool.repository.*;
import com.unlearnarc.topic.entity.Topic;
import com.unlearnarc.topic.repository.TopicRepository;
import com.unlearnarc.user.entity.User;
import com.unlearnarc.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import java.time.*;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties = {
    "spring.jpa.properties.hibernate.generate_statistics=true",
    "spring.datasource.url=jdbc:h2:mem:mindmap;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
})
@org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase(replace = org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(CourseMindMapService.class)
class CourseMindMapPersistenceTest {
    @Autowired CourseMindMapService service;
    @Autowired UserRepository users;
    @Autowired CourseRepository courses;
    @Autowired TopicRepository topics;
    @Autowired EnrolledCourseRepository enrollments;
    @Autowired TestResultRepository results;
    @Autowired UserTestAttemptRepository attempts;
    @Autowired EntityManager em;

    void score(String user, String topic, int earned, int total, String at) {
        var r = results.saveAndFlush(TestResult.builder().poolId("historical")
                .entityType(QuestionPool.ScopeType.TOPIC).entityId(topic).totalQuestions(1)
                .correctCount(0).wrongCount(1).skippedCount(0).totalPoints(total).earnedPoints(earned)
                .scorePercentage(99.0).passPercentage(90).passed(false).improvementNeeded(true).build());
        var a = attempts.saveAndFlush(UserTestAttempt.builder().userId(user).testId(r.getId()).build());
        em.createNativeQuery("UPDATE user_test_attempts SET created_at = :at WHERE id = :id")
                .setParameter("at", Instant.parse(at)).setParameter("id", a.getId()).executeUpdate();
    }

    @Test void oneStatementReturnsOrderedTopicsWithLatestOwnedScoresAndEnforcesEnrollment() {
        var user = users.saveAndFlush(User.builder().name("Learner").email("map@example.test").build());
        var other = users.saveAndFlush(User.builder().name("Other").email("other-map@example.test").build());
        var course = courses.saveAndFlush(Course.builder().name("Map course").imgUrl("")
                .totalTime(LocalTime.of(1, 0)).topicsCount(3).level(Course.CourseLevel.BEGINNER).build());
        enrollments.saveAndFlush(EnrolledCourse.builder().userId(user.getId()).courseId(course.getId()).build());
        Topic[] ts = new Topic[3];
        for (int i = 0; i < 3; i++) ts[i] = topics.saveAndFlush(Topic.builder().name("Topic " + i)
                .time(LocalTime.of(0, 10)).topicOrder((long)i).courseId(course.getId()).level(Topic.TopicLevel.BEGINNER).build());
        score(user.getId(), ts[0].getId(), 80, 100, "2026-06-01T12:00:00Z");
        score(user.getId(), ts[0].getId(), 20, 100, "2026-06-02T12:00:00Z");
        score(user.getId(), ts[0].getId(), 0, 0, "2026-06-03T12:00:00Z");
        score(user.getId(), ts[1].getId(), 60, 100, "2026-06-01T12:00:00Z");
        score(other.getId(), ts[1].getId(), 100, 100, "2026-06-04T12:00:00Z");
        em.clear();
        var stats = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        var map = service.generate(user.getEmail(), course.getId());
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
        assertThat(map.topics()).extracting(n -> n.name()).containsExactly("Topic 0", "Topic 1", "Topic 2");
        assertThat(map.completedTopics()).isEqualTo(1);
        assertThat(map.topics().getFirst().lastScore()).isEqualTo(20);
        assertThat(map.topics().getFirst().lastAttemptAt()).isEqualTo(Instant.parse("2026-06-02T12:00:00Z"));
        assertThat(map.topics().get(1).completed()).isFalse();
        assertThat(map.topics().get(2).lastScore()).isNull();
        assertThatThrownBy(() -> service.generate(other.getEmail(), course.getId())).isInstanceOf(EntityNotFoundException.class);
        topics.deleteAll(); topics.flush();
        assertThat(service.generate(user.getEmail(), course.getId()).topics()).isEmpty();
    }
}
