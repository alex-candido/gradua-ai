# Tarefas C1: E se? (cenários) e arrastar as cadeiras

Data: 15/12/2026. Status: aprovado em 15/12/2026.
Base: [spec.md](spec.md). Uma tarefa por vez: implementar → testar (saída resumida) → mostrar → commit com aprovação. Branch `c1-e-se`.

| # | Tarefa | Pronto quando |
|---|---|---|
| T01 | **Criar e listar cenários:** `POST` e `GET /me/plans/{id}/scenarios`; copia trilha, carga, limite, meta e ajustes do plano aberto; nome padrão "Cenário N"; limite de 5 por vínculo; `GET /me/plans/{id}` ganha `kind`, `name` e `mainId`; `GET /me/plans` continua só com os principais | testes: cópia das preferências e dos ajustes; nome padrão e nome dado (até 100); o 6º responde 400 `plan.scenario.limit`; mexer no cenário (preferência, ajuste) não muda o principal; histórico novo vale para os dois; `kind`, `name`, `mainId` no detalhe; a lista de cursos não mostra cenário; plano de outro aluno 404 |
| T02 | **Renomear, descartar e adotar:** `PATCH /me/plans/{id}` com `name` (só cenário); `DELETE /me/plans/{id}` (só cenário); `POST /me/plans/{id}/adopt` (o principal vira "Plano anterior (dd/mm)", o cenário vira principal e perde o `source_plan_id`) | testes: renomear; `name` no principal 400; descartar apaga o cenário e os ajustes; apagar o principal 400 `plan.scenario.main`; adotar troca os papéis numa transação e o índice de um principal por vínculo continua valendo; a lista de cursos aponta para o novo principal |
| T03 | **Cenário só mexe no futuro:** matrícula, resultados, "Seu histórico" e a semana pelo id de um cenário respondem 400 `plan.scenario.cycle`; o detalhe do cenário traz o ciclo sem pendência | testes: cada rota do ciclo, do histórico e da semana no cenário 400; o principal continua funcionando |
| T04 | **Comparar e soltar, em funções:** o que mudou de semestre entre o cenário e o principal; quais semestres aceitam soltar uma cadeira (só futuros; nada de feita, em curso ou atividade) | `bun test` das duas funções, com os casos da spec (seções 5 e 6) |
| T05 | **E se? na tela:** botão "E se?" com o menu dos cenários e "Novo cenário"; `/app/<id do cenário>` em modo cenário: faixa com as duas formaturas, "Renomear", "Descartar", "Adotar como principal"; marca "mudou" nas cadeiras; sem pendência do ciclo, sem matrícula, resultados e semana | criar, renomear, descartar e adotar pela tela; depois de adotar, a URL vai para o novo principal (computador e celular, sem erro no console) |
| T06 | **Arrastar e "Mover para…":** alça de arrasto nos cartões no computador; coluna de destino destacada; soltar = fixar; "Mover para…" no menu da cadeira; não coube → desfaz e avisa o motivo; coube e empurrou outras → aviso com o que mudou e "Desfazer" | arrastar no principal e no cenário; soltar antes do pré-requisito volta e avisa; no celular, "Mover para…" faz o mesmo |

T05 e T06 seguem o `06-processo-de-tela` (referências escolhidas antes, peças no `/ui`, conferência no Chrome e no celular).
