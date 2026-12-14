-- Excluir a conta arquiva por 30 dias antes de apagar de vez (spec A3, seção 9).
ALTER TABLE users ADD COLUMN archived_at TIMESTAMPTZ;

COMMENT ON COLUMN users.archived_at IS 'Quando a pessoa excluiu a conta; nulo em conta ativa. Entrar de novo em 30 dias permite resgatar; depois a tarefa do admin apaga';

CREATE INDEX idx_users_archived_at ON users (archived_at) WHERE archived_at IS NOT NULL;
