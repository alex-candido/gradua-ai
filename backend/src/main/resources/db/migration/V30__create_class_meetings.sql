-- Uma aula da semana de uma cadeira do semestre em curso (B2).
CREATE TABLE class_meetings (
    id         BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    attempt_id BIGINT      NOT NULL REFERENCES attempts (id) ON DELETE CASCADE,
    weekday    SMALLINT    NOT NULL,
    starts_at  TIME        NOT NULL,
    ends_at    TIME        NOT NULL,
    room       VARCHAR(60),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_class_meetings_weekday CHECK (weekday BETWEEN 1 AND 6),
    CONSTRAINT ck_class_meetings_times CHECK (ends_at > starts_at)
);

CREATE INDEX ix_class_meetings_attempt ON class_meetings (attempt_id);

COMMENT ON COLUMN class_meetings.weekday IS '1 segunda, 2 terça, 3 quarta, 4 quinta, 5 sexta, 6 sábado';
