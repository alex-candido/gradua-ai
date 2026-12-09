-- Cada importação de uma versão do repositório dados-curriculares.
CREATE TABLE data_imports (
    id          BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    version     VARCHAR(80)  NOT NULL,
    imported_at TIMESTAMPTZ  NOT NULL,
    status      SMALLINT     NOT NULL,
    message     TEXT,
    courses     INTEGER      NOT NULL DEFAULT 0,
    components  INTEGER      NOT NULL DEFAULT 0,
    CONSTRAINT ck_data_import_status CHECK (status IN (0, 1, 2))
);
COMMENT ON COLUMN data_imports.version IS 'Tag ou commit do dados-curriculares';
COMMENT ON COLUMN data_imports.status IS '0 processando, 1 concluída, 2 falhou (o catálogo anterior foi mantido)';
