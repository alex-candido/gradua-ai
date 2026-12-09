-- Trilha de interesse de uma estrutura curricular e as cadeiras que ela agrupa.

CREATE TABLE tracks (
    id            BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    curriculum_id BIGINT       NOT NULL REFERENCES curricula (id),
    slug          VARCHAR(80)  NOT NULL,
    name          VARCHAR(100) NOT NULL,
    description   VARCHAR(500),
    removed_at TIMESTAMPTZ,
    CONSTRAINT uq_track_slug UNIQUE (curriculum_id, slug),
    CONSTRAINT ck_track_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$')
);

CREATE TABLE track_components (
    track_id     BIGINT NOT NULL REFERENCES tracks (id),
    component_id BIGINT NOT NULL REFERENCES curricular_components (id),
    PRIMARY KEY (track_id, component_id)
);

CREATE INDEX ix_track_curriculum ON tracks (curriculum_id);
