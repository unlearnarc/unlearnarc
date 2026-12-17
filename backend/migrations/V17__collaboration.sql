-- Additive MySQL 8 migration. Existing users, skills, and sharing preferences are reused.
-- Availability defaults to off: no implicit matching from enrollment or domain interests.
CREATE TABLE IF NOT EXISTS collaboration_profile (
    user_id VARCHAR(36) NOT NULL PRIMARY KEY,
    available BIT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS collaboration_profile_skill (
    user_id VARCHAR(36) NOT NULL,
    skill_id VARCHAR(36) NOT NULL,
    UNIQUE KEY uk_collab_profile_skill (user_id, skill_id),
    KEY idx_collab_profile_skill (skill_id),
    CONSTRAINT fk_collab_profile_skill FOREIGN KEY (user_id) REFERENCES collaboration_profile(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS collaboration_idea (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    owner_id VARCHAR(36) NOT NULL,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(5000) NOT NULL,
    goal VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    KEY idx_collab_idea_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS collaboration_idea_skill (
    idea_id VARCHAR(36) NOT NULL,
    skill_id VARCHAR(36) NOT NULL,
    UNIQUE KEY uk_collab_idea_skill (idea_id, skill_id),
    CONSTRAINT fk_collab_idea_skill FOREIGN KEY (idea_id) REFERENCES collaboration_idea(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS collaboration_member (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    idea_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    UNIQUE KEY uk_collab_member (idea_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS collaboration_update (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    idea_id VARCHAR(36) NOT NULL,
    author_id VARCHAR(36) NOT NULL,
    body VARCHAR(3000) NOT NULL,
    link VARCHAR(1000),
    created_at DATETIME(6) NOT NULL,
    KEY idx_collab_update_idea (idea_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS collaboration_notification (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    idea_id VARCHAR(36) NOT NULL,
    message VARCHAR(200) NOT NULL,
    seen BIT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    KEY idx_collab_notification_user (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
