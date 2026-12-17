# Focus mode and learning days

Profile now includes **Focus on my own progress**. Enabled: hides the global leaderboard navigation, replaces direct leaderboard visits with the preference card, and suppresses rank checks/alerts. Points, rankings, contests, profile links, and scoring remain unchanged. This is a display/notification preference, not removal from public rankings. Disabling it opts into competition. Changing it clears the rank baseline so re-enabling does not celebrate stale changes.

New users default to focus mode. Existing users retain their competitive view **when V18 is applied before application startup**. Missing frontend flags retain legacy behavior for backward compatibility. Hibernate auto-update alone cannot preserve this migration distinction; apply the migration first, including deployments using `JPA_DDL_AUTO=update`.

Apply `backend/migrations/V18__learning_preferences.sql` once to existing MySQL databases. Fresh databases use `backend/schema.sql`. No existing streak/activity rows are rewritten.

The dashboard now shows self-reported learning days over a rolling 400-day window instead of a loss-based streak. Profile has a private chronological learning/rest calendar with reflection highlights. Students save a reflection or take an intentional rest day. Only today's entry (server date) can be written, and saving again replaces it. Rest days do not count as learning, earn points, or alter legacy counters. Days without entries never reset the learning-day total; entries older than the displayed window remain stored. Historical visits cannot honestly be called learning and remain separately visible as visit history.

Authenticated APIs:
- `PUT /api/v1/user-auth/me/learning-preferences` `{ "focusOwnProgress": true }`
- `GET /api/v1/user-auth/me/learning-days` (last 400 days)
- `PUT /api/v1/user-auth/me/learning-days/today` `{ "restDay": false, "reflection": "Learned binary search" }`

Reflections are plain text (up to 500 characters), scoped to the authenticated user, and never included in shared profiles. No endpoint accepts another student's ID.
