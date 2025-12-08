CREATE TABLE workout_set (
    id BIGSERIAL PRIMARY KEY,
    notion_id VARCHAR(255) NOT NULL,
    training_date DATE     NOT NULL,
    day_type VARCHAR(50),
    exercise VARCHAR(100),
    set_number INT,
    weight DOUBLE PRECISION,
    reps INT,
    rpe INT,
    notes VARCHAR(500),
    migrated_at TIMESTAMPTZ
);

CREATE INDEX idx_workout_notion_set
    ON workout_set (notion_id, set_number);
