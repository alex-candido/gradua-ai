-- O vínculo do aluno com um curso, numa estrutura, desde um semestre de ingresso.
CREATE TABLE enrollments (
    id                     BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id              UUID        NOT NULL,
    student_id             BIGINT      NOT NULL REFERENCES students (id) ON DELETE CASCADE,
    curriculum_id          BIGINT      NOT NULL REFERENCES curricula (id),
    entry_term             VARCHAR(6)  NOT NULL,
    status                 SMALLINT    NOT NULL,
    closed_at              TIMESTAMPTZ,
    previous_enrollment_id BIGINT      REFERENCES enrollments (id) ON DELETE SET NULL,
    created_at             TIMESTAMPTZ NOT NULL,
    updated_at             TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_enrollments_public_id UNIQUE (public_id),
    CONSTRAINT ck_enrollments_entry_term CHECK (entry_term ~ '^\d{4}\.[1-4]$'),
    CONSTRAINT ck_enrollments_status CHECK (status IN (0, 1, 2)),
    CONSTRAINT ck_enrollments_closed_at CHECK ((status = 0) = (closed_at IS NULL))
);
COMMENT ON COLUMN enrollments.status IS '0 ativo, 1 formado, 2 encerrado (mudou de curso ou estrutura, ou saiu)';
COMMENT ON COLUMN enrollments.previous_enrollment_id IS 'O vínculo de onde veio (mudança de curso ou estrutura)';
CREATE UNIQUE INDEX uq_enrollments_active_curriculum ON enrollments (student_id, curriculum_id) WHERE status = 0;
CREATE INDEX ix_enrollments_student ON enrollments (student_id);
