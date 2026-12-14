CREATE TABLE games (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    background_image TEXT,
    released DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_games_name ON games (lower(name));
