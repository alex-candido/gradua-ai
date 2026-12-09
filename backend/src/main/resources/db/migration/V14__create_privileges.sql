-- Ações finas (ex.: catalog:import) e quais papéis as concedem.
CREATE TABLE privileges (
    id   BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT uq_privileges_name UNIQUE (name)
);

CREATE TABLE roles_privileges (
    role_id      BIGINT NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    privilege_id BIGINT NOT NULL REFERENCES privileges (id) ON DELETE CASCADE,
    CONSTRAINT pk_roles_privileges PRIMARY KEY (role_id, privilege_id)
);
