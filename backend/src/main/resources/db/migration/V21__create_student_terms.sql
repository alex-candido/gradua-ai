-- Um semestre do aluno num vínculo; só existe quando começa (os futuros são calculados).
CREATE TABLE student_terms (
    id            BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enrollment_id BIGINT      NOT NULL REFERENCES enrollments (id) ON DELETE CASCADE,
    term          VARCHAR(6)  NOT NULL,
    status        SMALLINT    NOT NULL,
    closed_at     TIMESTAMPTZ,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_student_terms_term UNIQUE (enrollment_id, term),
    CONSTRAINT ck_student_terms_term CHECK (term ~ '^\d{4}\.[1-4]$'),
    CONSTRAINT ck_student_terms_status CHECK (status IN (0, 1, 2))
);
COMMENT ON COLUMN student_terms.status IS '0 em curso, 1 concluído, 2 trancado';
