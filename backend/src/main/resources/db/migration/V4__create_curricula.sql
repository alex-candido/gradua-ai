-- Estrutura curricular de um curso (ex.: 2024.1), com as horas exigidas.

CREATE TABLE curricula (
    id                 BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id          BIGINT      NOT NULL REFERENCES courses (id),
    code               VARCHAR(20) NOT NULL,
    current            BOOLEAN     NOT NULL DEFAULT FALSE,
    total_min_hours    INTEGER     NOT NULL,
    mandatory_hours    INTEGER     NOT NULL,
    elective_min_hours INTEGER     NOT NULL,
    activity_hours     INTEGER     NOT NULL,
    min_hours_per_term INTEGER,
    max_hours_per_term INTEGER,
    min_semesters      INTEGER     NOT NULL,
    max_semesters      INTEGER     NOT NULL,
    standard_semesters INTEGER     NOT NULL,
    removed_at TIMESTAMPTZ,
    CONSTRAINT uq_curriculum_code UNIQUE (course_id, code),
    CONSTRAINT ck_curriculum_hours CHECK (total_min_hours > 0 AND mandatory_hours >= 0
        AND elective_min_hours >= 0 AND activity_hours >= 0),
    CONSTRAINT ck_curriculum_term_hours CHECK ((min_hours_per_term IS NULL OR min_hours_per_term > 0)
        AND (max_hours_per_term IS NULL OR min_hours_per_term IS NULL OR max_hours_per_term >= min_hours_per_term)),
    CONSTRAINT ck_curriculum_semesters CHECK (min_semesters > 0
        AND max_semesters >= min_semesters
        AND standard_semesters BETWEEN min_semesters AND max_semesters)
);
COMMENT ON COLUMN curricula.current IS 'A estrutura vigente para quem entra hoje';
COMMENT ON COLUMN curricula.min_semesters IS 'Tempo mínimo de integralização em semestres';
COMMENT ON COLUMN curricula.max_semesters IS 'Tempo máximo de integralização em semestres';
COMMENT ON COLUMN curricula.standard_semesters IS 'Duração padrão do PPC em semestres';
COMMENT ON COLUMN curricula.min_hours_per_term IS 'Vazio quando o relatório do SIGAA não traz';
