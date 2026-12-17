-- MySQL 8: run once before deployment. Preserve existing accounts' UI.
ALTER TABLE `user` ADD COLUMN focus_own_progress boolean NOT NULL DEFAULT false;
ALTER TABLE `user` ALTER COLUMN focus_own_progress SET DEFAULT true;
CREATE TABLE learning_day (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    learning_date date NOT NULL,
    rest_day boolean NOT NULL,
    reflection VARCHAR(500) NOT NULL,
    CONSTRAINT uq_learning_day UNIQUE (user_id, learning_date)
);
