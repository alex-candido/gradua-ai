-- Links de uso único enviados por e-mail; guarda só o hash do token.
CREATE TABLE user_tokens (
    id         BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    purpose    SMALLINT    NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at    TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_user_tokens_hash UNIQUE (token_hash),
    CONSTRAINT ck_user_tokens_purpose CHECK (purpose IN (1, 2))
);
COMMENT ON COLUMN user_tokens.purpose IS '1 confirmar e-mail, 2 redefinir senha';
CREATE INDEX ix_user_tokens_user ON user_tokens (user_id);
