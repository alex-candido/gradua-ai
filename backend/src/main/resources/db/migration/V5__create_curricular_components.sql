-- Cadeira do catálogo da instituição (disciplina ou atividade) e suas equivalências.

CREATE TABLE curricular_components (
    id             BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT       NOT NULL REFERENCES institutions (id),
    kind           INTEGER      NOT NULL,
    code           VARCHAR(20)  NOT NULL,
    name           VARCHAR(200) NOT NULL,
    workload_hours INTEGER      NOT NULL,
    activity_type  SMALLINT,
    removed_at TIMESTAMPTZ,
    CONSTRAINT uq_curricular_component_code UNIQUE (institution_id, code),
    CONSTRAINT ck_curricular_component_workload CHECK (workload_hours > 0),
    CONSTRAINT ck_curricular_component_kind CHECK (
        (kind = 0 AND activity_type IS NULL)
        OR (kind = 1 AND activity_type BETWEEN 0 AND 3))
);
COMMENT ON COLUMN curricular_components.kind IS '0 disciplina, 1 atividade (discriminador da herança)';
COMMENT ON COLUMN curricular_components.activity_type IS
    'Só atividade: 0 TCC, 1 estágio, 2 atividades complementares, 3 extensão';

CREATE TABLE component_equivalences (
    component_id BIGINT      NOT NULL REFERENCES curricular_components (id),
    alternative  INTEGER     NOT NULL,
    code         VARCHAR(20) NOT NULL,
    CONSTRAINT pk_component_equivalence PRIMARY KEY (component_id, alternative, code),
    CONSTRAINT ck_component_equivalence_alternative CHECK (alternative > 0)
);
COMMENT ON COLUMN component_equivalences.alternative IS
    'Códigos com a mesma alternativa são exigidos juntos; basta cumprir uma alternativa';
