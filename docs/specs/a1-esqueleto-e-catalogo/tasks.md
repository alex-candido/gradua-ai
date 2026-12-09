# Tarefas A1: esqueleto e catálogo

Data: 09/12/2026. Status: aprovado (09/12/2026).
Base: [spec.md](spec.md). Uma tarefa por vez: implementar → testar → mostrar → commit com aprovação. Branch `a1-esqueleto-e-catalogo`, merge no `main` ao final (o deploy só existe a partir da T11).

| # | Tarefa | Pronto quando |
|---|---|---|
| T01 | **Repositório:** `.gitignore`, `.editorconfig`, `.env.example` documentado, `docker-compose.yml` só com o db, `README.md`, `CLAUDE.md` com as regras do projeto | `docker compose up db` sobe o Postgres 17 na porta do `.env` |
| T02 | **Backend base:** Spring Boot 4.1 + Java 21 + Maven Wrapper, pacote `br.com.graduaai`, `GraduaProperties` validado, `application.yml` com `${GRADUA_*}`, Flyway, `ddl-auto=validate`, `ApiPaths` (`/api/v1`), `ProblemDetail` central, OpenAPI, `Dockerfile`; serviço `api` no compose | `./mvnw verify` passa; sem `GRADUA_DATA_VERSION` a API não sobe e cita a variável (teste) |
| T03 | **Catálogo no banco:** migrations do bloco 2 (uma por model), entidades, enums com `@EnumeratedValue`, repositories | testes de repository com Testcontainers cobrem chaves únicas, CHECKs e o slug global do curso |
| T04 | **Importador:** trazer `CatalogImporter`, `DatasetReader`, `Dataset` e o runner do Integra; atualizar no lugar pela chave natural, `removed_at`, pré-requisitos com `source`, slug global do curso, transação e `data_imports` | testes: importar duas vezes não muda nada; cadeira que sumiu mantém o `id` e ganha `removed_at`; falha mantém o catálogo e grava `status = 2` |
| T05 | **Cálculo:** trazer os services e o `support/` de progresso, disponibilidade e plano | os testes do Integra passam sem mudar resultado |
| T06 | **API:** controllers e DTOs das 6 rotas da spec, com `@Tag`/`@Operation` | testes MockMvc de cada rota, incluindo 404 em `ProblemDetail` |
| T07 | **Frontend base:** Nuxt 4 + bun + Tailwind v4 + Pug, layout (cabeçalho, rodapé, logo Gradua Aí), cliente da API, `Dockerfile`; serviço `web` no compose | `docker compose up` sobe tudo e `/` abre com o nome Gradua Aí |
| T08 | **Catálogo nas telas:** `/`, `/institutions`, `/institutions/:slug`, `/courses/:course` (seletor de estrutura, abas Estrutura e Mapa) | as quatro rotas mostram dados reais da UFC; `?curriculum=` troca a estrutura |
| T09 | **Planejador:** `/planner` com o planejador do Integra (marcar, "estou no Nº semestre", opções, plano, "E se?"), rascunho no navegador | para um mesmo conjunto marcado, o plano é igual ao do Integra (conferido em 2 cursos) |
| T10 | **Páginas institucionais:** `/institutional/*` e `/transparency/*` (com fonte e versão do catálogo) | todas respondem 200 e o rodapé leva a elas |
| T11 | **Deploy (adiada: só quando o produto estiver pronto, decisão do usuário em 09/12/2026):** `vercel.json`, variáveis na Vercel, banco no Neon (o usuário cria o projeto e o banco) | push no `main` publica; as páginas respondem 200 no `*.vercel.app` |
