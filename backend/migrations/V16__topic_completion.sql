-- Completion is derived from durable, learner-owned quiz attempts, not a
-- mutable checkbox. Existing attempts qualify immediately; no backfill required.
-- A course completes only when every current topic has completed = 1.
-- Exactly 60% does not qualify. Pool pass_percentage is intentionally ignored.
-- Optional reporting view for MySQL 8; application reads the same source tables
-- directly, so ddl-auto installations do not require manual view provisioning.
CREATE OR REPLACE VIEW user_topic_completion AS
SELECT a.user_id, r.entity_id AS topic_id,
       MAX(r.earned_points * 100.0 / r.total_points) AS best_score,
       MAX(CASE WHEN r.earned_points * 100.0 > r.total_points * 60.0 THEN 1 ELSE 0 END) AS completed,
       MIN(CASE WHEN r.earned_points * 100.0 > r.total_points * 60.0 THEN r.created_at END) AS completed_at
FROM test_result r
JOIN (SELECT DISTINCT user_id, test_id FROM user_test_attempts) a ON a.test_id = r.id
WHERE r.entity_type = 'TOPIC' AND r.total_points > 0
  AND r.earned_points >= 0 AND r.earned_points <= r.total_points
GROUP BY a.user_id, r.entity_id;
