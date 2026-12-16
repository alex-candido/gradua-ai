# Gradua Aí: modelo lógico do banco

Data: 09/12/2026, revisto em 13/12/2026. Status: aprovado (blocos 1 a 4; `user_consents` aprovada em 13/12/2026; vários vínculos ativos aprovados em 14/12/2026; rascunho na API aprovado em 14/12/2026; `users.archived_at` aprovado em 15/12/2026; `attempts.source = 3` aprovado em 15/12/2026; `plan_credits` e `attempts.source = 4` (mudança de curso, C2) aprovados em 16/12/2026; `class_meetings`, `class_slots` e `attempts.teacher` aprovados em 14/12/2026; origem do quadro de `class_slots` revista e aprovada em 14/12/2026).
Base: [02-modelo-conceitual.md](02-modelo-conceitual.md). PostgreSQL 17, migrations Flyway.

## Convenções

- Tabelas e colunas em inglês, no plural (`users`), `snake_case`.
- PK `id BIGINT GENERATED ALWAYS AS IDENTITY`. O id nunca aparece na API.
- Recurso acessado por id na API ganha `public_id UUID` (v7) com índice único. Páginas públicas usam `slug` ou `username`.
- Datas em `TIMESTAMPTZ` (UTC). Tabelas editáveis têm `created_at` e `updated_at`.
- Enums como `SMALLINT` com número fixo, CHECK dos valores e `COMMENT ON COLUMN` com o significado de cada número. Nunca reaproveitar nem reordenar um número.
- Semestre letivo como texto `AAAA.P` (ex.: `2027.1`), com CHECK `^\d{4}\.[1-4]$`, quando não aponta para `academic_terms`.
- Uma migration por model, na ordem dos blocos. Papéis e privilégios entram por migration de seed (valem em todos os ambientes).

## Bloco 1: acesso e pessoas

```mermaid
erDiagram
  users ||--o{ user_identities : "entra com"
  users ||--o{ user_tokens : "recebe"
  users ||--o{ user_consents : "aceita"
  users ||--o{ users_roles : ""
  roles ||--o{ users_roles : ""
  roles ||--o{ roles_privileges : ""
  privileges ||--o{ roles_privileges : ""
  users ||--o{ audit_entries : "faz"
  users ||--o| students : "é"
  students ||--o| profiles : "publica"
  profiles ||--o{ profile_activities : "mostra"
```

### `users`: a conta

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `public_id` | UUID | NOT NULL, único |
| `email` | VARCHAR(255) | NOT NULL; único sem diferenciar maiúsculas (`lower(email)`) |
| `password_hash` | VARCHAR(255) | nulo para quem só entra com Google |
| `name` | VARCHAR(150) | NOT NULL |
| `enabled` | BOOLEAN | NOT NULL, padrão `true`; `false` bloqueia o login |
| `email_verified_at` | TIMESTAMPTZ | nulo até confirmar o e-mail |
| `last_login_at` | TIMESTAMPTZ | |
| `archived_at` | TIMESTAMPTZ | nulo; preenchido quando a pessoa exclui a conta, que fica 30 dias para resgatar |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

Excluir a conta (LGPD) primeiro a arquiva: `archived_at` preenchido, sessões encerradas, nada apagado. Entrar de novo nos 30 dias permite resgatar (limpa `archived_at`). Depois dos 30 dias, a tarefa manual do admin apaga a linha e tudo o que depende dela em cascata. Esse arquivamento de 30 dias é a única exclusão lógica do banco.

### `user_identities`: login com Google

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `user_id` | BIGINT | FK `users`, NOT NULL, ON DELETE CASCADE |
| `provider` | SMALLINT | NOT NULL; `1` = Google |
| `provider_user_id` | VARCHAR(255) | NOT NULL; o `sub` do OpenID Connect |
| `created_at` | TIMESTAMPTZ | NOT NULL |

Únicos: (`provider`, `provider_user_id`) e (`user_id`, `provider`).

### `user_tokens`: confirmação de e-mail e nova senha

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `user_id` | BIGINT | FK `users`, NOT NULL, ON DELETE CASCADE |
| `purpose` | SMALLINT | NOT NULL; `1` = confirmar e-mail, `2` = redefinir senha |
| `token_hash` | VARCHAR(64) | NOT NULL, único; só o hash SHA-256, nunca o token |
| `expires_at` | TIMESTAMPTZ | NOT NULL |
| `used_at` | TIMESTAMPTZ | nulo até ser usado; uso único |
| `created_at` | TIMESTAMPTZ | NOT NULL |

### `user_consents`: aceite dos termos e da política de privacidade

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `user_id` | BIGINT | FK `users`, NOT NULL, ON DELETE CASCADE |
| `document` | SMALLINT | NOT NULL; `1` = termos de uso, `2` = política de privacidade |
| `version` | VARCHAR(10) | NOT NULL; data do texto aceito (`AAAA-MM-DD`) |
| `ip_address` | INET | IP de quem aceitou; nulo se não vier |
| `accepted_at` | TIMESTAMPTZ | NOT NULL |

Único: (`user_id`, `document`, `version`). Só inserção: um texto novo gera um aceite novo, e o antigo fica como histórico. Sai junto com a conta (LGPD).

### `roles`, `privileges` e as junções

| Tabela | Colunas | Regra |
|---|---|---|
| `roles` | `id`, `name VARCHAR(50)` | `name` único, CHECK `LIKE 'ROLE\_%'` |
| `privileges` | `id`, `name VARCHAR(100)` | `name` único (ex.: `catalog:import`) |
| `users_roles` | `user_id`, `role_id` | PK composta; ON DELETE CASCADE nos dois lados |
| `roles_privileges` | `role_id`, `privilege_id` | PK composta; ON DELETE CASCADE nos dois lados |

Seed (migration):

| Papel | Privilégios |
|---|---|
| `ROLE_STUDENT` | nenhum |
| `ROLE_ADMIN` | `catalog:import`, `calendar:manage`, `users:read`, `tasks:run` |
| `ROLE_SUPERUSER` | os do admin + `users:manage`, `audit:read` |

O superuser é criado na subida da aplicação a partir de variáveis de ambiente, se ainda não existir. Nunca pelo site.

### `audit_entries`: o que admin e superuser fizeram

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `user_id` | BIGINT | FK `users`, ON DELETE SET NULL (o registro fica se a conta sumir) |
| `user_email` | VARCHAR(255) | NOT NULL; cópia do e-mail no momento da ação |
| `action` | VARCHAR(100) | NOT NULL; mesmo formato dos privilégios (ex.: `catalog:import`, `users:grant-role`) |
| `target` | VARCHAR(255) | o que foi afetado (ex.: `user:<public_id>`, `catalog:v2026.12`) |
| `details` | JSONB | dados extras da ação |
| `created_at` | TIMESTAMPTZ | NOT NULL |

Só inserção: nenhuma linha é alterada ou apagada pela aplicação. Índice em `created_at`.

As tarefas manuais do admin também ficam aqui. Ex.: `action` `tasks:purge-drafts`, `details` `{"deleted": 142, "olderThanDays": 30}`.

### `students`: o aluno

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `user_id` | BIGINT | FK `users`, NOT NULL, único, ON DELETE CASCADE |
| `aggregate_consent_at` | TIMESTAMPTZ | nulo = não consentiu com o uso anônimo dos dados em números coletivos |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

Criado junto com a conta de quem se cadastra pelo site (que recebe `ROLE_STUDENT`). Não tem `public_id`: a API trata sempre do aluno logado (`/me`). O nome vem de `users`.

### `profiles`: o perfil público

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `student_id` | BIGINT | FK `students`, NOT NULL, único, ON DELETE CASCADE |
| `username` | VARCHAR(40) | NOT NULL; único sem diferenciar maiúsculas; CHECK `^[a-z0-9-]{3,40}$`; é o `/u/:username` |
| `enabled` | BOOLEAN | NOT NULL, padrão `false`; desligado = "não encontrado" |
| `show_progress` | BOOLEAN | NOT NULL, padrão `true`; curso, % concluído, formatura prevista |
| `show_track` | BOOLEAN | NOT NULL, padrão `true` |
| `show_components` | BOOLEAN | NOT NULL, padrão `true`; cadeiras concluídas por área |
| `show_activities` | BOOLEAN | NOT NULL, padrão `true` |
| `internship_from` | VARCHAR(6) | semestre `AAAA.P`; nulo = não procura estágio |
| `research_available` | BOOLEAN | NOT NULL, padrão `false`; disponível para bolsa de pesquisa |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

O selo "conferido" não é coluna: vem de existir um histórico conferido em `official_transcripts` (bloco 3).

### `profile_activities`: atividades fora da sala

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `profile_id` | BIGINT | FK `profiles`, NOT NULL, ON DELETE CASCADE |
| `kind` | SMALLINT | NOT NULL; `1` = monitoria, `2` = iniciação científica, `3` = extensão, `4` = estágio |
| `term` | VARCHAR(6) | NOT NULL; semestre `AAAA.P` |
| `component_id` | BIGINT | FK `curricular_components` (bloco 2), opcional; a disciplina da monitoria, por exemplo |
| `position` | SMALLINT | NOT NULL; ordem de exibição |
| `created_at` | TIMESTAMPTZ | NOT NULL |

Sem texto livre (decisão do documento do produto).

### Fora das tabelas do domínio

As sessões ficam nas tabelas padrão do Spring Session JDBC (`spring_session`, `spring_session_attributes`), criadas pelo script oficial numa migration própria. A Vercel roda várias instâncias, por isso a sessão fica no banco.

## Bloco 2: catálogo

Vem do Integra (V1 a V10), com quatro mudanças: nomes no plural; atualização no lugar com marca de "fora do catálogo"; pré-requisitos oficiais e sugeridos numa tabela só; e o calendário (`academic_terms`), que é novo. O catálogo só é escrito pelo importador e pelo `/admin/calendar`.

```mermaid
erDiagram
  institutions ||--o{ campuses : "tem"
  institutions ||--o{ curricular_components : "catálogo"
  institutions ||--o{ academic_terms : "calendário"
  campuses ||--o{ courses : "oferece"
  courses ||--o{ curricula : "estruturas"
  curricula ||--o{ curriculum_components : "matriz"
  curricular_components ||--o{ curriculum_components : "aparece em"
  curriculum_components ||--o{ curriculum_component_prerequisites : "exige"
  curricular_components ||--o{ curriculum_component_prerequisites : "é pré-requisito"
  curricular_components ||--o{ component_equivalences : "equivale a"
  curricula ||--o{ tracks : "trilhas"
  tracks ||--o{ track_components : ""
  curricular_components ||--o{ track_components : ""
```

### Atualização do catálogo

Os dados do aluno (blocos 3 e 4) apontam para `curricula`, `curricular_components` e `tracks`. Por isso o importador:
- encontra cada linha pela **chave natural** (tabela abaixo) e atualiza no lugar; o `id` nunca muda;
- nunca apaga `institutions`, `campuses`, `courses`, `curricula`, `curricular_components` nem `tracks`: o que sumiu da fonte recebe `removed_at` e volta a `NULL` se reaparecer;
- recria livremente as tabelas que nenhum dado do aluno referencia: `curriculum_components`, `curriculum_component_prerequisites`, `component_equivalences` e `track_components`.

| Tabela | Chave natural |
|---|---|
| `institutions` | `slug` |
| `campuses` | `institution_id` + `slug` |
| `courses` | `slug` |
| `curricula` | `course_id` + `code` |
| `curricular_components` | `institution_id` + `code` |
| `tracks` | `curriculum_id` + `slug` |

### `institutions`: a instituição

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `slug` | VARCHAR(40) | NOT NULL, único; CHECK `^[a-z0-9]+(-[a-z0-9]+)*$`; é o `/institutions/:slug` |
| `acronym` | VARCHAR(20) | NOT NULL (ex.: UFC) |
| `name` | VARCHAR(150) | NOT NULL |
| `category` | SMALLINT | NOT NULL; `0` federal, `1` estadual, `2` municipal, `3` particular |
| `organization` | SMALLINT | NOT NULL; `0` universidade, `1` instituto federal, `2` centro universitário, `3` faculdade |
| `city` | VARCHAR(100) | NOT NULL; município da sede |
| `state` | VARCHAR(2) | NOT NULL; UF, CHECK `^[A-Z]{2}$` |
| `removed_at` | TIMESTAMPTZ | nulo = está na fonte; preenchido = saiu do catálogo |

### `campuses`: o campus

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `institution_id` | BIGINT | FK `institutions`, NOT NULL |
| `slug` | VARCHAR(40) | NOT NULL; CHECK `^[a-z0-9]+(-[a-z0-9]+)*$` |
| `name` | VARCHAR(100) | NOT NULL (ex.: Pici) |
| `city` | VARCHAR(100) | NOT NULL |
| `state` | VARCHAR(2) | NOT NULL; CHECK `^[A-Z]{2}$` |
| `country` | VARCHAR(2) | NOT NULL; ISO 3166-1 alfa-2, CHECK `^[A-Z]{2}$` |
| `removed_at` | TIMESTAMPTZ | nulo = está na fonte; preenchido = saiu do catálogo |

Único: (`institution_id`, `slug`).

### `courses`: o curso

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `campus_id` | BIGINT | FK `campuses`, NOT NULL |
| `slug` | VARCHAR(120) | NOT NULL, **único no catálogo inteiro**; CHECK `^[a-z0-9]+(-[a-z0-9]+)*$`; leva instituição e campus (`ufc-pici-engenharia-de-computacao`); é o `/courses/:course` |
| `name` | VARCHAR(150) | NOT NULL |
| `icon` | VARCHAR(50) | NOT NULL, padrão `graduation-cap`; ícone do Lucide |
| `color` | VARCHAR(7) | CHECK `^#[0-9a-f]{6}$` |
| `degree` | SMALLINT | NOT NULL; `0` bacharelado, `1` licenciatura, `2` tecnólogo |
| `modality` | SMALLINT | NOT NULL; `0` presencial, `1` a distância, `2` semipresencial |
| `shift` | SMALLINT | NOT NULL; `0` matutino, `1` vespertino, `2` noturno, `3` integral |
| `removed_at` | TIMESTAMPTZ | nulo = está na fonte; preenchido = saiu do catálogo |

### `curricula`: a estrutura curricular

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `course_id` | BIGINT | FK `courses`, NOT NULL |
| `code` | VARCHAR(20) | NOT NULL (ex.: `2024.1`) |
| `current` | BOOLEAN | NOT NULL, padrão `false`; a vigente para quem entra hoje |
| `total_min_hours` | INTEGER | NOT NULL, > 0 |
| `mandatory_hours` | INTEGER | NOT NULL, ≥ 0 |
| `elective_min_hours` | INTEGER | NOT NULL, ≥ 0 |
| `activity_hours` | INTEGER | NOT NULL, ≥ 0 |
| `min_hours_per_term` | INTEGER | nulo quando o SIGAA não traz; > 0 |
| `max_hours_per_term` | INTEGER | nulo quando o SIGAA não traz; ≥ mínimo |
| `min_semesters` | INTEGER | NOT NULL, > 0; tempo mínimo de integralização |
| `max_semesters` | INTEGER | NOT NULL, ≥ mínimo; prazo máximo, usado no aviso do plano |
| `standard_semesters` | INTEGER | NOT NULL, entre mínimo e máximo; duração padrão do PPC |
| `removed_at` | TIMESTAMPTZ | nulo = está na fonte; preenchido = saiu do catálogo |

Único: (`course_id`, `code`).

### `curricular_components`: a cadeira do catálogo

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `institution_id` | BIGINT | FK `institutions`, NOT NULL |
| `kind` | SMALLINT | NOT NULL; `0` disciplina, `1` atividade (discriminador da herança) |
| `code` | VARCHAR(20) | NOT NULL (ex.: `CK0211`) |
| `name` | VARCHAR(200) | NOT NULL |
| `workload_hours` | INTEGER | NOT NULL, > 0 |
| `activity_type` | SMALLINT | só atividade: `0` TCC, `1` estágio, `2` atividades complementares, `3` extensão; nulo para disciplina |
| `removed_at` | TIMESTAMPTZ | nulo = está na fonte; preenchido = saiu do catálogo |

Único: (`institution_id`, `code`). CHECK: disciplina sem `activity_type`, atividade com.

### `component_equivalences`: as equivalências de uma cadeira

| Coluna | Tipo | Regra |
|---|---|---|
| `component_id` | BIGINT | FK `curricular_components`, NOT NULL |
| `alternative` | INTEGER | NOT NULL, > 0; códigos com a mesma alternativa são exigidos juntos; basta cumprir uma alternativa |
| `code` | VARCHAR(20) | NOT NULL; código da cadeira equivalente |

PK: (`component_id`, `alternative`, `code`). Recriada a cada importação.

### `curriculum_components`: a cadeira dentro de uma estrutura

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `curriculum_id` | BIGINT | FK `curricula`, NOT NULL |
| `component_id` | BIGINT | FK `curricular_components`, NOT NULL |
| `nature` | SMALLINT | NOT NULL; `0` obrigatória, `1` optativa |
| `suggested_term` | INTEGER | > 0; nulo = optativa sem semestre |

Único: (`curriculum_id`, `component_id`). Recriada a cada importação.

### `curriculum_component_prerequisites`: os pré-requisitos

| Coluna | Tipo | Regra |
|---|---|---|
| `curriculum_component_id` | BIGINT | FK `curriculum_components`, NOT NULL |
| `prerequisite_id` | BIGINT | FK `curricular_components`, NOT NULL |
| `source` | SMALLINT | NOT NULL; `0` oficial (PPC), `1` sugerido (curadoria; não bloqueia o plano) |

PK: (`curriculum_component_id`, `prerequisite_id`). Junta as duas tabelas do Integra. Recriada a cada importação.

### `tracks`: a trilha

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `curriculum_id` | BIGINT | FK `curricula`, NOT NULL |
| `slug` | VARCHAR(80) | NOT NULL; CHECK `^[a-z0-9]+(-[a-z0-9]+)*$` |
| `name` | VARCHAR(100) | NOT NULL |
| `description` | VARCHAR(500) |  |
| `removed_at` | TIMESTAMPTZ | nulo = está na fonte; preenchido = saiu do catálogo |

Único: (`curriculum_id`, `slug`).

### `track_components`: as cadeiras da trilha

| Coluna | Tipo | Regra |
|---|---|---|
| `track_id` | BIGINT | FK `tracks`, NOT NULL |
| `component_id` | BIGINT | FK `curricular_components`, NOT NULL |

PK composta. Recriada a cada importação.

### `academic_terms`: o período letivo (novo)

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `institution_id` | BIGINT | FK `institutions`, NOT NULL |
| `code` | VARCHAR(6) | NOT NULL; `AAAA.P`, CHECK `^\d{4}\.[1-4]$` |
| `starts_on` | DATE | NOT NULL |
| `ends_on` | DATE | NOT NULL; CHECK `ends_on > starts_on` |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

Único: (`institution_id`, `code`). Cadastrado no `/admin/calendar`.

### `class_slots`: o quadro de horários da instituição (novo, B2)

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `institution_id` | BIGINT | FK `institutions`, NOT NULL |
| `shift` | SMALLINT | NOT NULL; `0` manhã (M), `1` tarde (T), `2` noite (N) |
| `slot` | SMALLINT | NOT NULL; CHECK 1–6 |
| `starts_at` | TIME | NOT NULL |
| `ends_at` | TIME | NOT NULL; CHECK `ends_at > starts_at` |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

Único: (`institution_id`, `shift`, `slot`). Traduz o código de horário do SIGAA (`24M12`) em horas. Preenchida na subida da API pelo `class-slots.csv`, depois da importação do catálogo, só para instituição sem quadro; a UFC primeiro (provisório até ser confirmado).

### `data_imports`: cada importação do `dados-curriculares`

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `version` | VARCHAR(80) | NOT NULL; tag ou commit |
| `imported_at` | TIMESTAMPTZ | NOT NULL |
| `status` | SMALLINT | NOT NULL; `0` processando, `1` concluída, `2` falhou (o catálogo anterior foi mantido) |
| `message` | TEXT |  |
| `courses` | INTEGER | NOT NULL, padrão 0 |
| `components` | INTEGER | NOT NULL, padrão 0 |

Índices nas FKs usadas em consulta (`curriculum_id`, `prerequisite_id`, `institution_id`).

## Bloco 3: trajetória

O que aconteceu de fato. Vale para todos os planos do aluno. Tudo é apagado em cascata quando a conta é excluída.

```mermaid
erDiagram
  students ||--o{ enrollments : "vínculos (N ativos)"
  curricula ||--o{ enrollments : "na estrutura"
  enrollments |o--o| enrollments : "veio de"
  enrollments ||--o{ student_terms : "semestres"
  student_terms ||--o{ attempts : "cadeiras"
  curricular_components ||--o{ attempts : "da cadeira"
  enrollments ||--o{ official_transcripts : "históricos"
  official_transcripts |o--o{ attempts : "conferiu"
```

### `enrollments`: o vínculo do aluno com o curso

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `public_id` | UUID | NOT NULL, único |
| `student_id` | BIGINT | FK `students`, ON DELETE CASCADE; nulo só em rascunho sem conta |
| `curriculum_id` | BIGINT | FK `curricula`, NOT NULL (o catálogo nunca apaga) |
| `entry_term` | VARCHAR(6) | NOT NULL; semestre de ingresso `AAAA.P` |
| `status` | SMALLINT | NOT NULL; `0` ativo, `1` formado, `2` encerrado (mudou de curso ou estrutura, ou saiu), `3` rascunho (passo a passo ainda não salvo) |
| `closed_at` | TIMESTAMPTZ | CHECK: preenchido se e só se `status` em (1, 2) |
| `draft_token_hash` | VARCHAR(64) | SHA-256 do token do cookie do navegador que criou o rascunho; CHECK: só com `status = 3`, e obrigatório se `student_id` for nulo |
| `previous_enrollment_id` | BIGINT | FK `enrollments`, ON DELETE SET NULL; o vínculo de onde veio (fluxo 5), para aproveitar o que foi cursado |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

CHECK: `student_id` preenchido se `status <> 3`. Índices: (`draft_token_hash`) WHERE `status = 3`; (`updated_at`) WHERE `status = 3`, para a limpeza.

Rascunho: nasce quando o passo a passo escolhe o curso, já com o plano principal; cada passo atualiza `updated_at`. Com a pessoa logada, já nasce com `student_id`. Em "Salvar meu plano": `student_id` preenchido, `status = 0`, `draft_token_hash` nulo. A tarefa "Apagar rascunhos abandonados" apaga os de `status = 3` com `updated_at` há mais de 30 dias (cascata leva semestres, tentativas e plano). O cookie `gradua_draft` (HttpOnly, Secure, SameSite=Lax) guarda um token aleatório por navegador; vários rascunhos podem ter o mesmo hash.

Índice único parcial: (`student_id`, `curriculum_id`) WHERE `status = 0`, ou seja, o aluno pode ter vários vínculos ativos (segunda graduação, dupla diplomação), mas só um por estrutura. Encerrar um vínculo é escolha do aluno ("Encerrar este curso") ou consequência de aceitar um cenário de mudança (fluxo 5).

### `student_terms`: um semestre do aluno

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `enrollment_id` | BIGINT | FK `enrollments`, NOT NULL, ON DELETE CASCADE |
| `term` | VARCHAR(6) | NOT NULL; `AAAA.P`, CHECK `^\d{4}\.[1-4]$` |
| `status` | SMALLINT | NOT NULL; `0` em curso, `1` concluído, `2` trancado |
| `closed_at` | TIMESTAMPTZ | quando o aluno registrou "como foi" ou trancou |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

Único: (`enrollment_id`, `term`). As datas do semestre vêm de `academic_terms` pela instituição do curso + `term`.

Semestres planejados não ficam aqui: são calculados pelo plano (bloco 4). Um semestre só existe nesta tabela quando o aluno o começa.

### `attempts`: o aluno cursando uma cadeira num semestre

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `student_term_id` | BIGINT | FK `student_terms`, NOT NULL, ON DELETE CASCADE |
| `component_id` | BIGINT | FK `curricular_components`, NOT NULL |
| `result` | SMALLINT | nulo = cursando; `0` aprovado, `1` reprovado, `2` trancado, `3` aproveitado (aproveitamento de estudos ou dispensa) |
| `hours` | INTEGER | só atividade: horas cumpridas (> 0); nulo = a carga da cadeira |
| `source` | SMALLINT | NOT NULL; `0` informado pelo aluno, `1` atalho "estou no Nº semestre", `2` histórico importado, `3` registrado no ciclo do semestre, `4` aproveitado na mudança de curso |
| `official_transcript_id` | BIGINT | FK `official_transcripts`, ON DELETE SET NULL; o histórico que confirmou esta tentativa |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

Coluna nova (B2): `teacher` VARCHAR(120), opcional: o professor da cadeira no semestre.

Único: (`student_term_id`, `component_id`). A mesma cadeira pode aparecer em semestres diferentes (reprovou em 2026.2, aprovou em 2027.1). O que o aluno cumpriu = tentativas com `result` 0 ou 3, mais as equivalências.

### `class_meetings`: uma aula da semana de uma cadeira (novo, B2)

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `attempt_id` | BIGINT | FK `attempts`, NOT NULL, ON DELETE CASCADE |
| `weekday` | SMALLINT | NOT NULL; `1` segunda a `6` sábado; CHECK 1–6 |
| `starts_at` | TIME | NOT NULL |
| `ends_at` | TIME | NOT NULL; CHECK `ends_at > starts_at` |
| `room` | VARCHAR(60) | opcional |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

Índice em `attempt_id`. Só cadeiras do semestre em curso têm aulas. Choque de horário não é bloqueado no banco.

### `official_transcripts`: histórico do SIGAA importado

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `enrollment_id` | BIGINT | FK `enrollments`, NOT NULL, ON DELETE CASCADE |
| `auth_code` | VARCHAR(64) | NOT NULL; código de autenticação impresso no histórico |
| `issued_on` | DATE | NOT NULL; data de emissão |
| `verification` | SMALLINT | NOT NULL; `0` não conferido, `1` conferido no SIGAA, `2` conferência falhou |
| `verified_at` | TIMESTAMPTZ | quando a conferência deu certo |
| `imported_at` | TIMESTAMPTZ | NOT NULL |

Único: (`enrollment_id`, `auth_code`). O PDF não é guardado: só os dados lidos dele viram `student_terms` e `attempts`. O selo "conferido" do perfil = existe um histórico com `verification = 1` no vínculo do curso mostrado.

## Bloco 4: planejamento

O que o aluno pretende. Cada plano guarda só as escolhas; os semestres futuros são calculados a partir da trajetória (bloco 3), do catálogo (bloco 2) e destas tabelas. O plano de quem não tem conta também fica aqui, num vínculo em rascunho (bloco 3); o navegador não guarda plano.

```mermaid
erDiagram
  enrollments ||--o{ plans : "principal + cenários"
  plans |o--o{ plans : "cenário de"
  tracks |o--o{ plans : "trilha escolhida"
  curricula |o--o{ plans : "estrutura simulada"
  plans ||--o{ plan_adjustments : "ajustes"
  curricular_components ||--o{ plan_adjustments : "da cadeira"
  plans ||--o{ share_links : "compartilhado por"
```

### `plans`: o plano principal ou um cenário

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `public_id` | UUID | NOT NULL, único; é o `/plans/:id` |
| `enrollment_id` | BIGINT | FK `enrollments`, NOT NULL, ON DELETE CASCADE |
| `kind` | SMALLINT | NOT NULL; `0` principal, `1` cenário |
| `name` | VARCHAR(100) | NOT NULL (ex.: "Plano principal", "E se eu reprovar Cálculo II") |
| `source_plan_id` | BIGINT | FK `plans`, ON DELETE SET NULL; de qual plano o cenário foi copiado |
| `target_curriculum_id` | BIGINT | FK `curricula`; só cenário de mudança de estrutura ou de curso (fluxo 5); nulo = a estrutura do vínculo |
| `track_id` | BIGINT | FK `tracks`; nulo = sem trilha |
| `max_hours_per_term` | INTEGER | > 0; nulo = o máximo da estrutura |
| `max_components_per_term` | SMALLINT | > 0; nulo = sem limite |
| `graduation_goal` | VARCHAR(6) | `AAAA.P`; meta de formatura; nulo = o mais cedo possível |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

Índice único parcial: (`enrollment_id`) WHERE `kind = 0`, ou seja, um principal por vínculo. CHECK: `source_plan_id` e `target_curriculum_id` só com `kind = 1`.

Aceitar um cenário: se ele não tem `target_curriculum_id`, vira o principal (o antigo principal vira cenário). Se tem, nasce um vínculo novo nessa estrutura (`previous_enrollment_id` = o atual), o atual é encerrado e o cenário vira o principal do vínculo novo.

### `plan_adjustments`: os ajustes à mão

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `plan_id` | BIGINT | FK `plans`, NOT NULL, ON DELETE CASCADE |
| `component_id` | BIGINT | FK `curricular_components`, NOT NULL |
| `kind` | SMALLINT | NOT NULL; `0` fixar no semestre, `1` adiar para não antes do semestre, `2` tirar do plano (optativa que o aluno não quer) |
| `term` | VARCHAR(6) | `AAAA.P`; obrigatório para `0` e `1`, nulo para `2` |
| `created_at` | TIMESTAMPTZ | NOT NULL |

Único: (`plan_id`, `component_id`): um ajuste por cadeira; ajustar de novo substitui. Criar um cenário copia os ajustes do plano de origem.

### `plan_credits`: o aproveitamento num cenário de mudança de curso

| Coluna | Tipo | Regra |
|---|---|---|
| `plan_id` | BIGINT | FK `plans`, NOT NULL, ON DELETE CASCADE |
| `component_id` | BIGINT | FK `curricular_components`, NOT NULL; a cadeira do curso novo |
| `from_code` | VARCHAR(20) | código da cadeira feita no curso antigo; nulo = marcada à mão sem dizer de onde |
| `status` | SMALLINT | NOT NULL; `0` aproveitada, `1` recusada (sugestão que o aluno disse que não vale) |
| `created_at` | TIMESTAMPTZ | NOT NULL |

PK: (`plan_id`, `component_id`). Só cenário com `target_curriculum_id`. O aproveitamento automático (código igual ou equivalência) e as sugestões são calculados, não guardados; ao adotar, os aproveitamentos viram `attempts` com `result = 3` e `source = 4` no vínculo novo, e as linhas daqui são apagadas ([spec C2](specs/c2-mudar-de-curso/spec.md)).

### `share_links`: link só de leitura do plano

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `plan_id` | BIGINT | FK `plans`, NOT NULL, ON DELETE CASCADE |
| `code` | VARCHAR(8) | NOT NULL, único; 8 caracteres Base32 Crockford; é o `/s/:code` |
| `scope` | SMALLINT | NOT NULL; `0` só o progresso, `1` progresso e plano semestre a semestre |
| `revoked_at` | TIMESTAMPTZ | nulo = ativo; preenchido = "não encontrado" |
| `created_at` | TIMESTAMPTZ | NOT NULL |

Só plano principal pode ser compartilhado (cenários nunca aparecem para terceiros): conferido no service.
