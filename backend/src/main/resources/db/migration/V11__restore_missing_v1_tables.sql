-- Databases that existed before Flyway were baselined at version 1, so V1 never ran on them.
-- V4 already restored auth_accounts for the same reason; this restores the three tables that are
-- still missing there (favorites, subscriptions, user_preferences). It is a no-op on fresh databases.

CREATE TABLE IF NOT EXISTS user_preferences (
    user_id UUID PRIMARY KEY,
    dark_mode BOOLEAN NOT NULL DEFAULT FALSE,
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    accessibility_settings JSONB NOT NULL DEFAULT '{}'::jsonb,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_preferences_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- video_id is VARCHAR without a foreign key to videos, matching the result of V9 and V10.
CREATE TABLE IF NOT EXISTS favorites (
    video_id VARCHAR(255) NOT NULL,
    user_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (video_id, user_id),
    CONSTRAINT fk_favorites_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS subscriptions (
    subscriber_id UUID NOT NULL,
    subscribed_to_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (subscriber_id, subscribed_to_id),
    CONSTRAINT fk_subscriptions_subscriber
        FOREIGN KEY (subscriber_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_subscriptions_subscribed_to
        FOREIGN KEY (subscribed_to_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_subscriptions_not_self CHECK (subscriber_id <> subscribed_to_id)
);

CREATE INDEX IF NOT EXISTS idx_favorites_user_id ON favorites (user_id);
CREATE INDEX IF NOT EXISTS idx_subscriptions_subscribed_to_id ON subscriptions (subscribed_to_id);
