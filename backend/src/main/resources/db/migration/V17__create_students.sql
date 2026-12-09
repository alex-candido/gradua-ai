-- O aluno, ligado a uma conta.
CREATE TABLE students (
    id                   BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id              BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    aggregate_consent_at TIMESTAMPTZ,
    created_at           TIMESTAMPTZ NOT NULL,
    updated_at           TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_students_user UNIQUE (user_id)
);
COMMENT ON COLUMN students.aggregate_consent_at IS 'Vazio = não consentiu com o uso anônimo em números coletivos';
