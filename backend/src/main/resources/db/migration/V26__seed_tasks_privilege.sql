-- Tarefas manuais do admin (ex.: apagar rascunhos abandonados).
INSERT INTO privileges (name) VALUES ('tasks:run');

INSERT INTO roles_privileges (role_id, privilege_id)
SELECT r.id, p.id FROM roles r JOIN privileges p ON p.name = 'tasks:run'
WHERE r.name IN ('ROLE_ADMIN', 'ROLE_SUPERUSER');
