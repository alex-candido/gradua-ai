-- O ciclo do semestre (B1) registra tentativas com origem própria, separadas do histórico inicial.
ALTER TABLE attempts DROP CONSTRAINT ck_attempts_source;
ALTER TABLE attempts ADD CONSTRAINT ck_attempts_source CHECK (source IN (0, 1, 2, 3));

COMMENT ON COLUMN attempts.source IS '0 informado pelo aluno, 1 atalho "estou no Nº semestre", 2 histórico importado, 3 registrado no ciclo do semestre';
