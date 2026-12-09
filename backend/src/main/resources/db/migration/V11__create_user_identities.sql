-- Contas externas ligadas ao usuário (Entrar com Google).
CREATE TABLE user_identities (
    id               BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id          BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    provider         SMALLINT     NOT NULL,
    provider_user_id VARCHAR(255) NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_user_identities_provider UNIQUE (provider, provider_user_id),
    CONSTRAINT uq_user_identities_user_provider UNIQUE (user_id, provider),
    CONSTRAINT ck_user_identities_provider CHECK (provider IN (1))
);
COMMENT ON COLUMN user_identities.provider IS '1 Google';
COMMENT ON COLUMN user_identities.provider_user_id IS 'O "sub" do OpenID Connect';
