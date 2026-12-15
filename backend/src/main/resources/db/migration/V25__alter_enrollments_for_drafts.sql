-- Rascunho do passo a passo: o vínculo nasce na API antes de salvar, sem aluno se a pessoa não entrou.
ALTER TABLE enrollments ALTER COLUMN student_id DROP NOT NULL;
ALTER TABLE enrollments ADD COLUMN draft_token_hash VARCHAR(64);

ALTER TABLE enrollments DROP CONSTRAINT ck_enrollments_status;
ALTER TABLE enrollments DROP CONSTRAINT ck_enrollments_closed_at;
ALTER TABLE enrollments ADD CONSTRAINT ck_enrollments_status CHECK (status IN (0, 1, 2, 3));
ALTER TABLE enrollments ADD CONSTRAINT ck_enrollments_closed_at CHECK ((status IN (1, 2)) = (closed_at IS NOT NULL));
ALTER TABLE enrollments ADD CONSTRAINT ck_enrollments_student CHECK (status = 3 OR student_id IS NOT NULL);
ALTER TABLE enrollments ADD CONSTRAINT ck_enrollments_draft_token
    CHECK ((draft_token_hash IS NULL OR status = 3) AND (student_id IS NOT NULL OR draft_token_hash IS NOT NULL));

COMMENT ON COLUMN enrollments.status IS '0 ativo, 1 formado, 2 encerrado (mudou de curso ou estrutura, ou saiu), 3 rascunho (passo a passo ainda não salvo)';
COMMENT ON COLUMN enrollments.student_id IS 'Nulo só em rascunho de quem não entrou na conta';
COMMENT ON COLUMN enrollments.draft_token_hash IS 'SHA-256 do token do cookie do navegador que criou o rascunho';

CREATE INDEX ix_enrollments_draft_token ON enrollments (draft_token_hash) WHERE status = 3;
CREATE INDEX ix_enrollments_draft_updated ON enrollments (updated_at) WHERE status = 3;
