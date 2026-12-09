-- Instituição de ensino (ex.: UFC).

CREATE TABLE institutions (
    id           BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    slug         VARCHAR(40)  NOT NULL,
    acronym      VARCHAR(20)  NOT NULL,
    name         VARCHAR(150) NOT NULL,
    category     SMALLINT     NOT NULL,
    organization SMALLINT     NOT NULL,
    city         VARCHAR(100) NOT NULL,
    state        VARCHAR(2)   NOT NULL,
    removed_at TIMESTAMPTZ,
    CONSTRAINT uq_institution_slug UNIQUE (slug),
    CONSTRAINT ck_institution_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT ck_institution_category CHECK (category IN (0, 1, 2, 3)),
    CONSTRAINT ck_institution_organization CHECK (organization IN (0, 1, 2, 3)),
    CONSTRAINT ck_institution_state CHECK (state ~ '^[A-Z]{2}$')
);
COMMENT ON COLUMN institutions.category IS '0 federal, 1 estadual, 2 municipal, 3 particular';
COMMENT ON COLUMN institutions.organization IS '0 universidade, 1 instituto federal, 2 centro universitário, 3 faculdade';
COMMENT ON COLUMN institutions.city IS 'Município da sede';
COMMENT ON COLUMN institutions.state IS 'UF da sede (ex.: CE)';
