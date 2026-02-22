CREATE TYPE movie_status AS ENUM ('PLANNED', 'WATCHING', 'COMPLETED', 'DROPPED');

CREATE TABLE user_movies (
                             id         BIGSERIAL PRIMARY KEY,
                             user_id    BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                             movie_id   BIGINT       NOT NULL REFERENCES movies(id) ON DELETE CASCADE,
                             status     movie_status NOT NULL DEFAULT 'PLANNED',
                             rating     SMALLINT     CHECK (rating IS NULL OR (rating >= 1 AND rating <= 10)),
                             created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
                             updated_at TIMESTAMP    NOT NULL DEFAULT NOW(),

                             CONSTRAINT uq_user_movie UNIQUE (user_id, movie_id)
);

CREATE INDEX idx_user_movies_user_id ON user_movies(user_id);
CREATE INDEX idx_user_movies_status  ON user_movies(user_id, status);