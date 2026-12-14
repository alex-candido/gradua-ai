-- O aluno cursando uma cadeira num semestre, com o resultado.
CREATE TABLE attempts (
    id              BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_term_id BIGINT      NOT NULL REFERENCES student_terms (id) ON DELETE CASCADE,
    component_id    BIGINT      NOT NULL REFERENCES curricular_components (id),
    result          SMALLINT,
    hours           INTEGER,
    source          SMALLINT    NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_attempts_component UNIQUE (student_term_id, component_id),
    CONSTRAINT ck_attempts_result CHECK (result IN (0, 1, 2, 3)),
    CONSTRAINT ck_attempts_hours CHECK (hours > 0),
    CONSTRAINT ck_attempts_source CHECK (source IN (0, 1, 2))
);
COMMENT ON COLUMN attempts.result IS 'Vazio = cursando; 0 aprovado, 1 reprovado, 2 trancado, 3 aproveitado';
COMMENT ON COLUMN attempts.hours IS 'Só atividade: horas cumpridas; vazio = a carga da cadeira';
COMMENT ON COLUMN attempts.source IS '0 informado pelo aluno, 1 atalho "estou no Nº semestre", 2 histórico importado';
CREATE INDEX ix_attempts_component ON attempts (component_id);
