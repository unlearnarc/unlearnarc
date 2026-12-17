# Collaborate

Authenticated students can post project ideas, select required skills from the existing catalog, request to join, review requests, and keep a private team project log with HTTPS repository/demo/task-board links. Project mindsets are learning, portfolio, and startup. This is a collaboration space, not a hosted execution environment or a claim of verified teamwork credentials.

## Pages

The desktop sidebar and mobile drawer include **Collaborate** (`/collaborate`). Dedicated pages:

- `/collaborate`: paginated discovery, filtered by status and catalog skill.
- `/collaborate/new`: idea creation (1–15 required catalog skills).
- `/collaborate/skills`: self-declared contribution skills (up to 30), plus explicit matching opt-in.
- `/collaborate/projects`: ideas owned by or joined by the current student.
- `/collaborate/notifications`: durable notifications and read state.
- `/collaborate/ideas/:id`: idea, team roster, join requests, and owner controls.
- `/collaborate/ideas/:id/workspace`: accepted teammates and owner only; shared project updates and links.

## Reuse and privacy

- Existing `User`, `Skill`, authentication, API envelope, React Query, and student layout are reused. There is no second user or skills catalog.
- There was no existing student-to-skill declaration. `collaboration_profile` and its skill-ID mapping provide only the missing opt-in preferences; course enrollment and domain interests are deliberately **not** treated as proven skill.
- A student's name is displayed for collaboration activity. Public profile links reuse `profile_share_token` and disappear on fresh responses when sharing is revoked. Collaboration never enables sharing automatically and never returns account email, points, region, or other private account fields.
- Join introductions are visible only to the applicant and idea owner. Public idea pages show accepted teammates, not other pending/rejected applicants.
- Workspace content is returned only to the owner or accepted members. All writes derive the actor from the authenticated account. Owner-only request decisions and status changes are enforced server-side.
- Project text is rendered as plain React text. Optional shared links must be absolute HTTPS URLs without embedded credentials; the server does not fetch them.

## Notifications and workflow

On idea creation, active students who opted into matching and declared **at least one** required skill receive exactly one in-app notification per idea, even if several skills match. The owner is excluded. Turning availability off stops future match notifications, not join-request/decision messages or existing history. Matching is prospective: changing skill preferences does not backfill old ideas.

The idea owner receives join-request notifications; applicants receive acceptance/decline notifications. Repeated join submissions and identical decisions are idempotent. Idea row locking serializes joins and decisions, with a database uniqueness constraint as a backstop. Notifications and the action creating them commit in the same database transaction. Notifications poll every 30 seconds while the collaboration layout is open.

This version uses **in-app notifications**, not email or browser background push. Existing Web Push is dedicated to local-productivity reminders and is not duplicated or repurposed. No notification permission or VAPID configuration is required for collaboration.

Owners may set OPEN (accepting requests), BUILDING, COMPLETED, or CLOSED. Existing pending requests can be reviewed while OPEN or BUILDING. COMPLETED/CLOSED workspaces remain readable but cannot receive updates until reopened. Team membership does not depend on having all required skills: students can explain their contribution or learning intent, and the owner decides.

## Backend API

All endpoints are under `/api/v1/collaborate`, require `ROLE_USER`, and use the existing `ApiResponse` wrapper:

- `GET/PUT /profile`: `{ available, skillIds }`.
- `GET /ideas?status=&skill=&mine=false&page=0`: 20-item pages.
- `POST /ideas`: `{ title, description, goal, skillIds }`.
- `GET /ideas/{id}`: idea, role flags, own request status, privacy-filtered roster.
- `POST /ideas/{id}/requests`: `{ message }`.
- `PUT /ideas/{id}/requests/{memberId}`: `{ status: "ACCEPTED" | "REJECTED" }`.
- `PUT /ideas/{id}/status`: `{ status }`.
- `GET/POST /ideas/{id}/updates`: 30-item pages or `{ body, link }`.
- `GET /notifications?page=0`: 30-item pages.
- `GET /notifications/unread`: unread count.
- `PUT /notifications/{id}/read`: idempotent, recipient-owned.

## Deployment

`backend/migrations/V17__collaboration.sql` contains additive MySQL 8 tables. Apply it through your normal migration process before deploying with `JPA_DDL_AUTO=validate`; the repository does not configure Flyway auto-execution. With the existing `JPA_DDL_AUTO=update` default, Hibernate can create these tables at startup. No existing rows are migrated or altered and matching is off until each student opts in. `backend/schema.sql` also includes these tables for fresh installs.

## Validation

- Backend: `cd backend && ./mvnw -Dapp.build.directory=target/collaboration-check -Dtest=CollaborationPersistenceTest,CollaborationControllerTest test`. A separate build output prevents IDE-generated class files from interfering with Maven validation.
- Student: `cd student && npx tsc -b && npx vite build`.
- UI: with Vite running, `cd student && npx playwright test collaboration.func.spec.ts --project=functional`. The collaboration UI tests stub API responses for deterministic two-role journeys; the persistence tests exercise real repositories and the service with H2.

Future extensions could include opt-in Web Push delivery through the existing push infrastructure, team tasks, member withdrawal/removal, owner editing, moderation/reporting, and a portfolio export. These are not implemented in this release.
