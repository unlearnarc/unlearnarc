# Topic and course completion

- A topic completes when an authenticated learner scores **strictly above 60%** of available points on a TOPIC-scoped quiz. Exactly 60% does not qualify.
- Use the unrounded earned/total ratio. Pool-specific pass percentages do not control completion.
- Completion uses the best valid historical topic score; later failures do not erase it.
- A course completes only when it has at least one topic and every current topic is complete. A course/domain quiz never substitutes for topic quizzes. Adding a topic changes the course denominator.
- Enrollment and manually checking a study activity do not grant topic completion.

## Persistence and deployment

`test_result` plus learner-owned `user_test_attempts` remain the durable source of truth. Existing attempts are evaluated automatically under the new rule, without a backfill or a duplicate mutable status table. `backend/migrations/V16__topic_completion.sql` provides the optional MySQL `user_topic_completion` reporting view, including best score and first qualifying completion date. Apply it with your normal migration process if SQL reporting is needed. The backend does not depend on the view.

This intentionally replaces the former above-65% rule and course-quiz shortcut. Previously shortcut-completed courses may now appear incomplete until their topic quizzes qualify.

## API and UI

`GET /api/v1/enrollments/course/{courseId}/progress` exposes topic best scores, completion flags, completed/total counts, and course completion. See the enrollment controller for the exact configured route.

Course details explain the rule and display each topic's status. Daily insights add `completed` and `bestScore`; daily selection uses completion for maintenance practice without inventing question-level mastery or suppressing weaknesses/revision. Daily mixed-topic practice does not itself grant topic completion: take the dedicated topic quiz.

Study tasks add `topicCompleted` and `bestTopicScore`. New plan generation skips completed topics; started revisions remain intact. Test tasks require a qualifying topic quiz before manual task completion. Other activity checkboxes still represent activity completion, not quiz mastery. Regenerate a plan to refresh not-started topics after new quiz results.
