# Spec A2: conta e acesso

Data: 09/12/2026, revista em 13/12/2026. Status: aprovada (13/12/2026).
Base: [01-produto.md](../../01-produto.md) (seções 6.3 e 10), [03-modelo-logico.md](../../03-modelo-logico.md) (bloco 1). Backend de login portado do BRZN.

## 1. Objetivo

Permitir criar conta, entrar (e-mail e senha ou Google), recuperar a senha e administrar o sistema. Ao final, o aluno tem uma conta (ainda sem plano salvo, que é a A3) e o admin opera catálogo, calendário e usuários.

## 2. Escopo

**Entra**
- Tabelas do bloco 1: `users`, `user_identities`, `user_tokens`, `user_consents`, `roles`, `privileges`, `users_roles`, `roles_privileges`, `audit_entries`, `students`. Sessões do Spring Session JDBC.
- Cadastro, login, logout, confirmação de e-mail, esqueci a senha, trocar a senha, login com Google.
- Aceite dos termos de uso e da política de privacidade, com data, versão e IP.
- Superuser criado na subida a partir de variáveis de ambiente.
- Modal de login (`?auth=`) e modal de configurações (abas Conta e Segurança).
- `/admin`, `/admin/users`, `/admin/imports`, `/admin/catalog`, `/admin/calendar`, `/admin/audit`.
- Versão do catálogo na página `/transparency/data` (ficou da A1).

**Não entra**
- Plano salvo, primeiro acesso, exportar e excluir a conta: A3.
- `profiles` e `profile_activities` (tabelas e aba Perfil): parte D.
- Aba Notificações: parte B. Aba Aparência: fora do MVP.

## 3. Banco

Uma migration por model do bloco 1, depois das do catálogo, mais uma migration de seed com os papéis e privilégios e outra com o script oficial do Spring Session JDBC. Exatamente como no modelo lógico.

## 4. Segurança

Portado do BRZN (`SecurityConfig`, `AppUserDetailsService`, `AppOidcUser`, `GoogleOidcUserService`, `AuthService`, `AccountService`):

- Sessão no servidor (cookie `HttpOnly`, `SameSite=Lax`), guardada no banco pelo Spring Session JDBC.
- CSRF no modo SPA do Spring (`csrf.spa()`): o frontend devolve o `X-XSRF-TOKEN`.
- Papéis e privilégios viram `GrantedAuthority`. Hierarquia: `ROLE_SUPERUSER` ⊃ `ROLE_ADMIN` ⊃ `ROLE_STUDENT`.
- Regras por URL: `/api/v1/public/**` e o catálogo (`/institutions`, `/courses`) abertos; `/api/v1/me/**` exige login; `/api/v1/admin/**` exige `ROLE_ADMIN`; ações finas com `@PreAuthorize("hasAuthority('...')")`.
- Senha com BCrypt, mínimo de 8 caracteres. Mensagem de login errado genérica (não revela se o e-mail existe).
- Conta com `enabled = false` não entra.
- Toda ação de admin e superuser grava uma linha em `audit_entries`.
- IP real atrás do proxy com `server.forward-headers-strategy=framework` (o `ForwardedHeaderFilter` lê o `X-Forwarded-For` e corrige o `getRemoteAddr()`). O cabeçalho só vale vindo do proxy: a API não pode ser acessada direto, sem passar por ele.

## 5. Fluxos

- **Aceite:** a versão atual dos termos e da política é uma constante no código, trocada junto com o texto publicado. O cadastro exige `acceptedTerms = true` e grava os dois aceites com o IP. O `/me` diz se falta o aceite da versão atual (`consentRequired`); com ele, o site abre `?auth=consent`, que não fecha sem aceitar. Vale para quem entra pelo Google pela primeira vez e para todos quando o texto mudar.
- **Cadastro:** nome, e-mail, senha e aceite → cria `users` + `students` + `ROLE_STUDENT`, entra logado e envia o e-mail de confirmação. Sem e-mail confirmado o aluno usa tudo, com um aviso no topo.
- **Google:** primeiro login cria a conta (e-mail já confirmado); se já existe conta com o mesmo e-mail confirmado, liga o Google a ela.
- **Esqueci a senha:** pede o e-mail → sempre responde "se existir, enviamos" → link com token de uso único (1 hora) → nova senha → encerra as outras sessões da pessoa.
- **Confirmar e-mail:** link com token (24 horas); reenviar pelo aviso do topo.
- **Trocar a senha** (Segurança): pede a atual; quem só tem Google cria uma pelo "esqueci a senha".
- **Superuser:** na subida, se `GRADUA_SUPERUSER_EMAIL` estiver definida e não houver conta com ele, cria com `ROLE_SUPERUSER` e a senha de `GRADUA_SUPERUSER_PASSWORD`.
- **Dar e tirar admin:** só o superuser, em `/admin/users`; a mudança encerra as sessões da pessoa e vai para a auditoria.

## 6. E-mails

Pelo Resend quando `GRADUA_RESEND_API_KEY` estiver definida; sem ela (local), o conteúdo vai para o log, com o link. Dois e-mails: confirmar e-mail e redefinir senha, em texto simples com o link para `GRADUA_FRONTEND_URL`.

## 7. Variáveis novas

| Variável | Obrigatória | Para quê |
|---|---|---|
| `GRADUA_FRONTEND_URL` | sim | montar os links dos e-mails e o retorno do Google |
| `GRADUA_SUPERUSER_EMAIL`, `GRADUA_SUPERUSER_PASSWORD` | não (as duas juntas) | criar o superuser na subida |
| `GRADUA_GOOGLE_CLIENT_ID`, `GRADUA_GOOGLE_CLIENT_SECRET` | não (as duas juntas) | login com Google; sem elas o botão não aparece |
| `GRADUA_RESEND_API_KEY`, `GRADUA_MAIL_FROM` | não (as duas juntas) | enviar e-mails; sem elas, vão para o log |

Todas validadas em `GraduaProperties` e documentadas no `.env.example`.

## 8. API

| Método e rota | Acesso | Faz |
|---|---|---|
| `POST /api/v1/public/auth/register` | público | cria a conta e entra |
| `POST /api/v1/public/auth/login` | público | entra com e-mail e senha |
| `POST /api/v1/auth/logout` | logado | sai |
| `POST /api/v1/public/auth/password/forgot` | público | envia o link de nova senha |
| `POST /api/v1/public/auth/password/reset` | público | troca a senha pelo token |
| `POST /api/v1/public/auth/email/confirm` | público | confirma o e-mail pelo token |
| `POST /api/v1/me/email/resend` | logado | reenvia a confirmação |
| `GET /api/v1/me` | logado | conta, papéis, privilégios, formas de login, se falta o aceite |
| `POST /api/v1/me/consents` | logado | aceita a versão atual dos termos e da política |
| `PATCH /api/v1/me` | logado | muda o nome |
| `PUT /api/v1/me/password` | logado | troca a senha |
| `GET /api/v1/public/auth/providers` | público | se o Google está ligado |
| `GET /api/v1/public/catalog` | público | versão e data da última importação |
| `GET /api/v1/admin/dashboard` | admin | contagens: contas, alunos, cursos, última importação |
| `GET /api/v1/admin/users?q=` | admin | contas paginadas |
| `PUT /api/v1/admin/users/{publicId}/roles` | superuser (`users:manage`) | dá ou tira `ROLE_ADMIN` |
| `PATCH /api/v1/admin/users/{publicId}` | superuser (`users:manage`) | ativa ou bloqueia a conta |
| `GET /api/v1/admin/imports` | admin | importações |
| `POST /api/v1/admin/imports` | admin (`catalog:import`) | importa uma versão informada (mesmo serviço da subida) |
| `GET /api/v1/admin/catalog` | admin | cursos com estruturas e cadeiras fora do catálogo (`removed_at`) |
| `GET`, `POST`, `PUT`, `DELETE /api/v1/admin/calendar` | admin (`calendar:manage`) | períodos letivos por instituição |
| `GET /api/v1/admin/audit` | superuser (`audit:read`) | auditoria paginada |

Login com Google pelas rotas do Spring (`/oauth2/authorization/google`), como no BRZN.

## 9. Telas

- **Cabeçalho:** "Entrar" sem login; com login, o nome e um menu (Configurações, Admin se for admin, Sair).
- **Modal de login** (`?auth=login|signup|forgot|reset&token=`, também `?auth=confirm&token=` e `?auth=consent`): troca entre as telas sem sair da página; depois de entrar, volta para onde estava.
- **Modal de configurações:** Conta (nome, e-mail, situação da confirmação) e Segurança (trocar senha, Google ligado ou não).
- **Aviso de e-mail não confirmado** no topo, com "reenviar".
- **`/admin`:** menu lateral com Painel, Usuários, Importações, Catálogo, Calendário e Auditoria (este só para superuser).
- **`/transparency/data`:** mostra a versão e a data do catálogo.

## 10. Critérios de aceite

- Cadastro cria conta, aluno e `ROLE_STUDENT`, e a pessoa sai logada.
- E-mail repetido (sem diferenciar maiúsculas) é recusado com 409.
- Cadastro sem `acceptedTerms` é recusado com 400; com ele, grava os dois aceites com versão e IP.
- Conta do Google sem aceite tem `consentRequired = true` até `POST /me/consents`.
- Com `X-Forwarded-For` vindo do proxy, o aceite grava o IP do aluno, e não o do proxy.
- Login errado responde 401 com mensagem genérica; conta bloqueada não entra.
- Sem login, `/api/v1/me` responde 401; aluno em `/api/v1/admin/**` responde 403; admin em `/api/v1/admin/audit` responde 403.
- Token de nova senha usado ou vencido é recusado; usar o token encerra as outras sessões.
- Superuser é criado na subida só uma vez.
- Dar `ROLE_ADMIN` grava na auditoria e derruba as sessões da pessoa.
- Importar uma versão pelo admin usa o mesmo importador da subida e aparece em `/admin/imports`.
- Período letivo com código fora de `AAAA.P` ou fim antes do início é recusado com 400.
- Sem as variáveis do Google, `providers` diz que está desligado e o botão não aparece.
- Sem as variáveis do Resend, os e-mails aparecem no log com o link.

## 11. Testes

Testcontainers para repositories e fluxos de login (como o `AuthFlowIntegrationTest` do BRZN). Google com o `oidcLogin()` do Spring Security Test, sem chamar o Google. Resend nunca chamado em teste.

## 12. Decisões para conferir

1. `profiles` fica para a parte D, não nesta migration.
2. Sem e-mail confirmado o aluno usa tudo, com aviso (não bloqueia).
3. Modal de configurações só com Conta e Segurança agora; Aparência fora do MVP.
4. Hierarquia de papéis: superuser também é admin e aluno nas regras (mas só tem `students` quem se cadastrou pelo site).
5. Local sem Resend: e-mails no log.
6. Sem limite de tentativas de login nesta parte (entra antes do lançamento, junto com o deploy).
7. Aceite numa tabela própria (`user_consents`), com histórico por versão, em vez de colunas em `users`.
8. A política de privacidade em `/transparency/privacy` precisa ser reescrita (conta, nome, e-mail, Google, sessão, IP do aceite, exclusão) antes de o cadastro ir ao ar.
