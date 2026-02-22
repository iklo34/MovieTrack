CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    email      VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
                   CHECK (email LIKE '%@%.%')
                   CHECK (username ~ '^[a-zA-Z0-9_]+$')

);



INSERT INTO users (username, email) VALUES ('demo_user', 'demo@example.com');