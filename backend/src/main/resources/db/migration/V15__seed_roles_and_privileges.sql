INSERT INTO roles (name) VALUES ('ROLE_STUDENT'), ('ROLE_ADMIN'), ('ROLE_SUPERUSER');

INSERT INTO privileges (name) VALUES
    ('catalog:import'), ('calendar:manage'), ('users:read'), ('users:manage'), ('audit:read');

INSERT INTO roles_privileges (role_id, privilege_id)
SELECT r.id, p.id FROM roles r JOIN privileges p
    ON (r.name = 'ROLE_ADMIN' AND p.name IN ('catalog:import', 'calendar:manage', 'users:read'))
    OR r.name = 'ROLE_SUPERUSER';
