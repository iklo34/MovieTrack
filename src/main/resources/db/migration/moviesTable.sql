CREATE TABLE movies (
                        id           BIGSERIAL PRIMARY KEY,
                        tmdb_id      INTEGER      NOT NULL UNIQUE,
                        title        VARCHAR(500) NOT NULL,
                        release_year SMALLINT,
                        poster_path  VARCHAR(500),
                        overview     TEXT,
                        created_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_movies_tmdb_id ON movies(tmdb_id);