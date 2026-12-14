-- Aceite dos termos de uso e da política de privacidade; só inserção, um texto novo gera um aceite novo.
CREATE TABLE user_consents (
    id          BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    document    SMALLINT    NOT NULL,
    version     VARCHAR(10) NOT NULL,
    ip_address  INET,
    accepted_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_user_consents_version UNIQUE (user_id, document, version),
    CONSTRAINT ck_user_consents_document CHECK (document IN (1, 2))
);
COMMENT ON COLUMN user_consents.document IS '1 termos de uso, 2 política de privacidade';
