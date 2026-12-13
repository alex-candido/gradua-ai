# Tarefas A2: conta e acesso

Data: 09/12/2026, revisto em 13/12/2026. Status: aprovado (13/12/2026).
Base: [spec.md](spec.md). Uma tarefa por vez: implementar → testar (saída resumida) → mostrar → commit com aprovação. Branch `a2-conta-e-acesso`.

| # | Tarefa | Pronto quando |
|---|---|---|
| T01 | **Banco de acesso:** migrations de `users`, `user_identities`, `user_tokens`, `roles`, `privileges` (com junções), `audit_entries`, `students`; seed de papéis e privilégios; Spring Session JDBC; entidades e repositories | testes de banco: e-mail único sem diferenciar maiúsculas, CHECK do papel, seed com 3 papéis e 5 privilégios |
| T02 | **Login com senha:** Spring Security portado do BRZN (sessão, CSRF SPA, hierarquia de papéis), `register`, `login`, `logout`, `GET/PATCH /me`, `PUT /me/password`, variáveis novas em `GraduaProperties` | testes: cadastro cria conta + aluno + `ROLE_STUDENT`; e-mail repetido 409; login errado 401 genérico; conta bloqueada não entra; `/me` sem login 401 |
| T03 | **Superuser e auditoria:** criação na subida pelas variáveis; serviço de auditoria usado pelas ações de admin | testes: criado uma vez só; sem as variáveis nada acontece |
| T04 | **E-mails e tokens:** envio pelo Resend ou pelo log; confirmar e-mail, reenviar, esqueci a senha, nova senha | testes: token usado ou vencido recusado; nova senha encerra as outras sessões; resposta do "esqueci" igual para e-mail que existe ou não |
| T05 | **Google:** `oauth2Login` portado do BRZN, `providers` | testes com `oidcLogin()`: primeiro login cria conta confirmada; e-mail existente é ligado; sem variáveis, desligado |
| T06 | **API do admin:** dashboard, usuários (papéis e bloqueio), importações (listar e importar), catálogo, calendário, auditoria; `GET /public/catalog` | testes: aluno 403 em `/admin`; admin 403 em `/admin/audit`; dar admin grava auditoria e derruba sessões; período inválido 400 |
| T07 | **Login no site:** cliente com CSRF e cookie, estado da sessão, cabeçalho com menu, modal de login (`?auth=`), aviso de e-mail não confirmado | entrar, sair, cadastrar, esqueci e nova senha funcionam pela tela (conferido local) |
| T08 | **Configurações:** modal com Conta e Segurança | mudar o nome e a senha pela tela |
| T09 | **Telas do admin:** layout com menu lateral e as seis telas; versão do catálogo em `/transparency/data` | admin e superuser veem o que podem; aluno é mandado para o início |
| T10 | **Aceite dos termos e da política:** migration e model de `user_consents`; versão atual numa constante; `acceptedTerms` no cadastro; `consentRequired` no `/me`; `POST /me/consents`; `server.forward-headers-strategy=framework` | testes: cadastro sem aceite 400; com aceite grava os dois documentos com versão e IP; IP do `X-Forwarded-For` gravado; Google sem aceite com `consentRequired`; aceitar de novo a mesma versão não duplica |
