-- Quadro de horários de uma instituição: traduz o código do SIGAA (24M12) em horas.
CREATE TABLE class_slots (
    id             BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    institution_id BIGINT      NOT NULL REFERENCES institutions (id),
    shift          SMALLINT    NOT NULL,
    slot           SMALLINT    NOT NULL,
    starts_at      TIME        NOT NULL,
    ends_at        TIME        NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_class_slots UNIQUE (institution_id, shift, slot),
    CONSTRAINT ck_class_slots_shift CHECK (shift IN (0, 1, 2)),
    CONSTRAINT ck_class_slots_slot CHECK (slot BETWEEN 1 AND 6),
    CONSTRAINT ck_class_slots_times CHECK (ends_at > starts_at)
);

COMMENT ON COLUMN class_slots.shift IS '0 manhã (M), 1 tarde (T), 2 noite (N)';
