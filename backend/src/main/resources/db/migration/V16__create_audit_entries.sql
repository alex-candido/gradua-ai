-- O que admin e superuser fizeram; a aplicação só insere.
CREATE TABLE audit_entries (
    id         BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    BIGINT       REFERENCES users (id) ON DELETE SET NULL,
    user_email VARCHAR(255) NOT NULL,
    action     VARCHAR(100) NOT NULL,
    target     VARCHAR(255),
    details    JSONB,
    created_at TIMESTAMPTZ  NOT NULL
);
COMMENT ON COLUMN audit_entries.user_email IS 'Cópia do e-mail no momento da ação';
CREATE INDEX ix_audit_entries_created_at ON audit_entries (created_at);
