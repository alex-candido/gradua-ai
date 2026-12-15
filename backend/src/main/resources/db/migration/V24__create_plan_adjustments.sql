-- Ajustes à mão de um plano: fixar, adiar ou tirar uma cadeira.
CREATE TABLE plan_adjustments (
    id           BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    plan_id      BIGINT      NOT NULL REFERENCES plans (id) ON DELETE CASCADE,
    component_id BIGINT      NOT NULL REFERENCES curricular_components (id),
    kind         SMALLINT    NOT NULL,
    term         VARCHAR(6),
    created_at   TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_plan_adjustments_component UNIQUE (plan_id, component_id),
    CONSTRAINT ck_plan_adjustments_kind CHECK (kind IN (0, 1, 2)),
    CONSTRAINT ck_plan_adjustments_term CHECK (term ~ '^\d{4}\.[1-4]$'),
    CONSTRAINT ck_plan_adjustments_term_by_kind CHECK ((kind = 2) = (term IS NULL))
);
COMMENT ON COLUMN plan_adjustments.kind IS '0 fixar no semestre, 1 adiar para não antes do semestre, 2 tirar do plano';
COMMENT ON COLUMN plan_adjustments.term IS 'AAAA.P; obrigatório para fixar e adiar, vazio para tirar';
