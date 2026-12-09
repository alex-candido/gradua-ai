# Spec A1: esqueleto e catálogo

Data: 09/12/2026. Status: aprovada (09/12/2026).
Base: [01-produto.md](../../01-produto.md) (seções 6.3, 8 e 10), [03-modelo-logico.md](../../03-modelo-logico.md) (bloco 2).

## 1. Objetivo

Criar o projeto do Gradua Aí e deixá-lo no ar fazendo o que o Integra faz hoje: encontrar o curso, ver a estrutura e o mapa de pré-requisitos, e montar um plano sem conta. É a base sobre a qual A2 (conta) e A3 (plano salvo) são construídas.

## 2. Escopo

**Entra**
- Repositório com backend, frontend, Docker Compose e deploy na Vercel.
- Migrations do bloco 2 (catálogo).
- Importador do `dados-curriculares`, adaptado para atualizar no lugar.
- Cálculo de progresso, disponibilidade e plano, trazidos do Integra.
- Páginas públicas: `/`, `/institutions`, `/institutions/:slug`, `/courses/:course`, `/planner`, `/institutional/*`, `/transparency/*`.

**Não entra (vem depois)**
- Bloco 1 (contas, papéis, auditoria) e Spring Session: A2.
- Blocos 3 e 4, `/plans`, salvar o plano: A3. Em `/planner`, o botão "Salvar" não aparece ainda.
- `/admin`: A2. Na A1, a importação só acontece na subida.
- Cadastro do calendário (`/admin/calendar`): A2. A tabela `academic_terms` já nasce na A1.
- Do Integra, ficam de fora: `/plans` com planos do navegador, `/docs/*` e o selo "não oficial" separado (vira `source = 1` dos pré-requisitos).

## 3. Esqueleto

```
gradua-ai/
├── backend/            Spring Boot 4.1, Java 21, Maven Wrapper
├── frontend/           Nuxt 4 (SSR), bun, Tailwind v4, Vue com Pug
├── docs/               documentos e specs
├── docker-compose.yml  db (Postgres 17) + api + web
├── vercel.json         services frontend e backend, como no Integra
├── .env.example        todas as variáveis, documentadas
├── CLAUDE.md           regras do projeto (aprovação por etapa, convenções)
└── README.md
```

- **Backend:** pacote `br.com.graduaai`, por camada (`config`, `controller`, `dto`, `model`, `repository`, `service`, cada um com `support/` quando precisar). `ddl-auto=validate`. Rotas em `/api/v1`.
- **Configuração:** prefixo `GRADUA_` (`GRADUA_DB_URL`, `GRADUA_DB_USER`, `GRADUA_DB_PASSWORD`, `GRADUA_DATA_VERSION`, `GRADUA_API_PORT`, `GRADUA_WEB_PORT`), lidas por `GraduaProperties` validado: faltou, a API não sobe e diz qual variável definir.
- **Portas locais** diferentes das do Integra, para os dois rodarem juntos (ex.: db 5438, api 8081, web 3001).
- **Vercel e Neon:** projeto novo na Vercel e banco novo no Neon, criados pelo usuário. Endereço provisório `*.vercel.app` até o domínio `graduaai.com.br`.
- **Identidade visual:** a do Integra, com o nome Gradua Aí, até a identidade própria ser definida.

## 4. Banco

Uma migration por model do bloco 2, na ordem das FKs: `institutions`, `campuses`, `courses`, `curricula`, `curricular_components` (com `component_equivalences`), `curriculum_components` (com `curriculum_component_prerequisites`), `tracks` (com `track_components`), `academic_terms`, `data_imports`. Enums com número fixo, CHECK e `COMMENT ON COLUMN`.

## 5. Importador

Trazido do Integra (`CatalogImporter`, `DatasetReader`, `Dataset`, `DataImportRunner`), com as mudanças do modelo lógico:

- Na subida, lê `GRADUA_DATA_VERSION` pelo jsDelivr. Se a última importação concluída já é dessa versão, não faz nada.
- Encontra cada linha pela chave natural e atualiza no lugar; o que sumiu da fonte recebe `removed_at`; o que voltou perde a marca.
- Recria `curriculum_components`, pré-requisitos, equivalências e `track_components` de cada estrutura importada.
- Pré-requisitos de `curation/` entram com `source = 1`.
- O `slug` do curso é montado com instituição, campus e nome (`ufc-pici-engenharia-de-computacao`).
- Tudo numa transação: se falhar, nada muda, e `data_imports` registra `status = 2` com a mensagem.

## 6. Cálculo

Trazidos do Integra sem mudar o comportamento: `ProgressService`, `AvailabilityService`, `StudyPlanService`, `TermPlanner`, `Requirement` e suas implementações, `Transcript`, `PlanOptions`, `CoherenceAlerts`. Os testes do Integra vêm junto. Pré-requisito com `source = 1` não bloqueia, como hoje.

## 7. API

| Método e rota | Devolve |
|---|---|
| `GET /api/v1/institutions?q=` | instituições (busca por nome ou sigla) |
| `GET /api/v1/institutions/{slug}` | a instituição com campi e cursos |
| `GET /api/v1/courses?q=` | busca de cursos (para a caixa de busca do início) |
| `GET /api/v1/courses/{slug}?curriculum=` | o curso, a lista de estruturas e a estrutura escolhida (a vigente se omitida), com cadeiras, pré-requisitos e trilhas |
| `GET /api/v1/courses/{slug}/check?curriculum=&...` | conferência do que o aluno marcou (o `check` do Integra) |
| `GET /api/v1/courses/{slug}/plan?curriculum=&...` | progresso e plano calculados (o `plan` do Integra) |

Os parâmetros do aluno (cadeiras feitas, horas de atividades, trilha, carga) são os mesmos do Integra. Erros em `ProblemDetail`. Swagger com `@Tag` e `@Operation` em português.

## 8. Páginas

| Rota | Conteúdo |
|---|---|
| `/` | apresentação e busca do curso |
| `/institutions` | lista de instituições |
| `/institutions/:slug` | campi e cursos, com busca |
| `/courses/:course` | seletor de estrutura (`?curriculum=`), abas "Estrutura" (cadeiras por semestre, trilhas) e "Mapa" (pré-requisitos); botão "Planejar" leva a `/planner?course=...&curriculum=...` |
| `/planner` | o planejador do Integra: marcar o que já cursou (com "estou no Nº semestre"), opções, plano e "E se?"; o rascunho fica no navegador |
| `/institutional/*` | sobre, como funciona, contato |
| `/transparency/*` | dados (fonte e versão do catálogo), privacidade, termos, cookies |

Componentes e composables do Integra reaproveitados onde servirem; os de `plans/` e `docs/` não.

## 9. Critérios de aceite

- **Subida do zero:** com `.env` a partir do `.env.example`, `docker compose up` sobe db, api e web, roda as migrations e importa o catálogo.
- **Variável faltando:** sem `GRADUA_DATA_VERSION`, a API não sobe e a mensagem cita a variável.
- **Importar duas vezes a mesma versão** não cria nem altera nenhuma linha.
- **Importar uma versão em que uma cadeira sumiu:** a cadeira continua com o mesmo `id` e ganha `removed_at`.
- **Importação com erro:** o catálogo anterior continua igual e `data_imports` tem `status = 2`.
- **Curso:** `/courses/ufc-pici-engenharia-de-computacao` mostra a estrutura vigente; `?curriculum=` troca a estrutura.
- **Planejador:** os mesmos dados marcados dão o mesmo plano que o Integra.
- **Deploy:** um push no `main` publica na Vercel, e as páginas acima respondem 200.

## 10. Testes

JUnit 5. Repositórios e importador com Testcontainers (Postgres 17), nunca H2. Os testes de cálculo do Integra passam sem alteração de resultado. Frontend com Vitest nos composables trazidos.

## 11. Decisões para conferir

1. Portas locais diferentes das do Integra.
2. Identidade visual do Integra até existir a do Gradua Aí.
3. Botão "Salvar" do `/planner` só na A3.
4. `academic_terms` nasce na A1 (tabela vazia), com a tela na A2.
5. Rotas da API trocam `curricula/{slug}` por `courses/{slug}?curriculum=`, para seguir as páginas.
