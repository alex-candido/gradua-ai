# Gradua Aí

Planejador acadêmico para alunos de graduação. Produto em [`docs/01-produto.md`](docs/01-produto.md).

## Aprovação por etapa (regra mais importante)

Ciclo: produto → modelo conceitual → modelo lógico → por parte: spec → tarefas → código → revisão → deploy.

- Nenhuma etapa começa sem aprovação explícita da anterior ("sim", "aprovado", "pode seguir"). "Ótimo" ou "perfeito" não é aprovação.
- Uma tarefa por vez: implementar → testar → mostrar → commit só com aprovação.
- Documento aprovado que muda volta para "em revisão".
- Push só quando pedido. O `main` publica em produção (a partir da T11 da A1).

## Onde está cada coisa

| Pasta | Conteúdo |
|---|---|
| `docs/` | `01-produto`, `02-modelo-conceitual`, `03-modelo-logico`, `04-ui-ux`, `05-ui-mapa`, `06-processo-de-tela` |
| `docs/specs/<parte>/` | `spec.md` e `tasks.md` de cada parte (A1, A2, A3, B...) |
| `backend/` | Spring Boot 4.1, Java 21, pacote `br.com.graduaai` (camadas + `exception/` para erros da API) |
| `frontend/` | Nuxt 4, bun, Tailwind v4, Vue com Pug |

## Telas

- Toda página ou modal nova segue o [`docs/06-processo-de-tela.md`](docs/06-processo-de-tela.md), do passo 0 ao 9: referências mostradas e escolhidas antes de construir, peça no `/ui` antes da tela, conferência no Chrome e no celular antes de mostrar.
- Credenciais de teste ficam no `test-account.local.txt` (fora do git). Em desenvolvimento podem aparecer no chat; nunca em commit, doc ou código.

## Convenções

- Código, tabelas, rotas e endpoints em inglês; documentos e textos da tela em português.
- Pacotes por camada (`config`, `controller`, `dto`, `model`, `repository`, `service`), apoio em `support/` da camada.
- Enums gravados como número fixo (`@EnumeratedValue`), coluna `SMALLINT` com CHECK e `COMMENT ON COLUMN`.
- Uma migration por model; nunca editar migration commitada.
- Depois de cada migration nova, rodar `python3 scripts/annotate-models.py` (com o banco no ar) para atualizar o esquema no topo dos models.
- Toda configuração por variável de ambiente `GRADUA_*`, documentada no `.env.example` e validada em `GraduaProperties`.
- Sem comentários óbvios no código; só uma linha onde a regra não é óbvia.
- Nos controllers, toda rota tem acima um comentário com método e exemplo de chamada (`// GET /api/v1/institutions/ufc`), como no `InstitutionController`.
- Testes de banco com Testcontainers (Postgres 17), nunca H2.
- Commits em português: `tipo(escopo): descrição`.

## Não faça

- Não leia nem escreva `.env` (use o `.env.example`).
- Não chame APIs externas reais em testes.
