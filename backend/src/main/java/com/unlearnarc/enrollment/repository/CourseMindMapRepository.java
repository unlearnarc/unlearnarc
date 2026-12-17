package com.unlearnarc.enrollment.repository;

import com.unlearnarc.enrollment.entity.EnrolledCourse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;

/** One scoped bulk read; no entities, answer snapshots, or per-topic queries. */
public interface CourseMindMapRepository extends Repository<EnrolledCourse, String> {
    interface Row {
        String getCourseId();
        String getCourseName();
        String getTopicId();
        String getTopicName();
        Double getBestScore();
        Double getLastScore();
        Object getLastAttemptAt();

        /** Native timestamp representations differ between MySQL and H2. */
        default Instant lastAttemptInstant() {
            Object value = getLastAttemptAt();
            if (value == null) return null;
            if (value instanceof Instant instant) return instant;
            if (value instanceof java.sql.Timestamp timestamp) return timestamp.toInstant();
            if (value instanceof java.time.OffsetDateTime timestamp) return timestamp.toInstant();
            if (value instanceof java.time.LocalDateTime timestamp) return timestamp.toInstant(java.time.ZoneOffset.UTC);
            throw new IllegalStateException("Unsupported attempt timestamp type: " + value.getClass().getName());
        }
    }

    @Query(value = """
        WITH enrolled AS (
            SELECT c.id, c.name, e.user_id
            FROM enrolled_courses e
            JOIN course c ON c.id = e.course_id
            JOIN `user` u ON u.id = e.user_id
            WHERE u.email = :email AND u.is_active = true AND c.id = :courseId
        ), scored AS (
            SELECT r.entity_id,
                   r.earned_points * 100.0 / r.total_points AS score,
                   a.created_at AS attempted_at,
                   ROW_NUMBER() OVER (
                       PARTITION BY r.entity_id
                       ORDER BY a.created_at DESC, r.created_at DESC, a.id DESC
                   ) AS position
            FROM enrolled e
            JOIN topic t ON t.course_id = e.id
            JOIN test_result r ON r.entity_id = t.id AND r.entity_type = 'TOPIC'
            JOIN user_test_attempts a ON a.test_id = r.id AND a.user_id = e.user_id
            WHERE r.total_points > 0 AND r.earned_points >= 0 AND r.earned_points <= r.total_points
        ), scores AS (
            SELECT entity_id, MAX(score) AS best_score,
                   MAX(CASE WHEN position = 1 THEN score END) AS last_score,
                   MAX(CASE WHEN position = 1 THEN attempted_at END) AS last_attempt_at
            FROM scored GROUP BY entity_id
        )
        SELECT e.id AS courseId, e.name AS courseName, t.id AS topicId, t.name AS topicName,
               s.best_score AS bestScore, s.last_score AS lastScore, s.last_attempt_at AS lastAttemptAt
        FROM enrolled e
        LEFT JOIN topic t ON t.course_id = e.id
        LEFT JOIN scores s ON s.entity_id = t.id
        ORDER BY t.topic_order, t.id
        """, nativeQuery = true)
    List<Row> load(@Param("email") String email, @Param("courseId") String courseId);
}
