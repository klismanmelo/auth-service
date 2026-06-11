CREATE TABLE IF NOT EXISTS users (
    id          UUID         NOT NULL PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255),
    username    VARCHAR(255),
    provider    VARCHAR(50)  NOT NULL DEFAULT 'local',
    external_id VARCHAR(255)
);
