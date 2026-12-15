-- O plano principal ou um cenário: só as escolhas do aluno; os semestres futuros são calculados.
CREATE TABLE plans (
    id                      BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id               UUID         NOT NULL,
    enrollment_id           BIGINT       NOT NULL REFERENCES enrollments (id) ON DELETE CASCADE,
    kind                    SMALLINT     NOT NULL,
    name                    VARCHAR(100) NOT NULL,
    source_plan_id          BIGINT       REFERENCES plans (id) ON DELETE SET NULL,
    target_curriculum_id    BIGINT       REFERENCES curricula (id),
    track_id                BIGINT       REFERENCES tracks (id),
    max_hours_per_term      INTEGER,
    max_components_per_term SMALLINT,
    graduation_goal         VARCHAR(6),
    created_at              TIMESTAMPTZ  NOT NULL,
    updated_at              TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_plans_public_id UNIQUE (public_id),
    CONSTRAINT ck_plans_kind CHECK (kind IN (0, 1)),
    CONSTRAINT ck_plans_scenario_only CHECK (kind = 1 OR (source_plan_id IS NULL AND target_curriculum_id IS NULL)),
    CONSTRAINT ck_plans_max_hours CHECK (max_hours_per_term > 0),
    CONSTRAINT ck_plans_max_components CHECK (max_components_per_term > 0),
    CONSTRAINT ck_plans_graduation_goal CHECK (graduation_goal ~ '^\d{4}\.[1-4]$')
);
COMMENT ON COLUMN plans.kind IS '0 principal, 1 cenário';
COMMENT ON COLUMN plans.target_curriculum_id IS 'Só cenário de mudança de estrutura ou de curso; vazio = a estrutura do vínculo';
COMMENT ON COLUMN plans.max_hours_per_term IS 'Vazio = o máximo da estrutura';
COMMENT ON COLUMN plans.max_components_per_term IS 'Vazio = sem limite';
COMMENT ON COLUMN plans.graduation_goal IS 'Meta de formatura AAAA.P; vazio = o mais cedo possível';
CREATE UNIQUE INDEX uq_plans_main ON plans (enrollment_id) WHERE kind = 0;
