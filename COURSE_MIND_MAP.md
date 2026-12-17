# Course mind map

Enrolled learners see a small **Open Mind Map** link on course details. It opens `/courses/:id/mind-map`, showing the course root and ordered topic branches. Hover or keyboard-focus a topic for completion and last quiz score; tap also works on touch devices. Empty courses and unavailable maps have explicit states.

## Backend

`GET /api/v1/enrollments/course/{courseId}/mind-map` uses the authenticated principal's email; it never accepts a user ID from the client. Missing, inactive, or unenrolled accounts receive no course data (404).

`CourseMindMapRepository` performs **one SQL statement**, including account resolution, enrollment authorization, course metadata, ordered topics, best topic score and latest valid topic score. It uses scoped CTEs and a window function (MySQL 8+). It does not hydrate test results or answer snapshots, fetch global learner history, or issue per-topic queries. Existing enrollment, attempt-user, and result-entity indexes support these joins. No schema migration is required.

Completion is based on the unrounded earned/total ratio being strictly greater than 60% on any valid historical topic quiz. Latest score comes from the most recent valid owned topic attempt (attempt timestamp, result timestamp, then attempt ID break ties). Invalid point totals are ignored. Course quizzes and daily practice do not count as topic quizzes. A later low score is displayed but does not erase completion. Empty courses are not complete.

Response fields: `courseId`, `courseName`, `completed`, `completedTopics`, `totalTopics`, and ordered `topics` (`topicId`, `name`, `completed`, `lastScore`, `lastAttemptAt`). Unattempted scores/timestamps may be null or omitted under the API's null serialization policy.

## Validation

- `CourseMindMapTest`: strict threshold, best-vs-last distinction, empty courses, missing enrollment.
- `CourseMindMapPersistenceTest`: real SQL against H2 MySQL mode, one-statement assertion, topic ordering, ownership isolation, invalid scores, latest-attempt timestamp, empty courses.
- `student/tests/ui/course-mind-map.func.spec.ts`: entry link, single map request, keyboard/touch stats, unenrolled deep links, empty map, responsive width.
