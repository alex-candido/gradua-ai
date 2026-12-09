-- Período letivo de uma instituição (ex.: UFC 2027.1), cadastrado pelo admin.
CREATE TABLE academic_terms (
    id             BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT      NOT NULL REFERENCES institutions (id),
    code           VARCHAR(6)  NOT NULL,
    starts_on      DATE        NOT NULL,
    ends_on        DATE        NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_academic_terms_code UNIQUE (institution_id, code),
    CONSTRAINT ck_academic_terms_code CHECK (code ~ '^\d{4}\.[1-4]$'),
    CONSTRAINT ck_academic_terms_dates CHECK (ends_on > starts_on)
);
