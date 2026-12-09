-- Conta de acesso: e-mail, senha (vazia para quem só entra com Google) e situação.
CREATE TABLE users (
    id                BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id         UUID         NOT NULL,
    email             VARCHAR(255) NOT NULL,
    password_hash     VARCHAR(255),
    name              VARCHAR(150) NOT NULL,
    enabled           BOOLEAN      NOT NULL DEFAULT TRUE,
    email_verified_at TIMESTAMPTZ,
    last_login_at     TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL,
    updated_at        TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_users_public_id UNIQUE (public_id)
);
CREATE UNIQUE INDEX uq_users_email ON users (lower(email));
