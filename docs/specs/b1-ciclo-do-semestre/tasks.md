# Tarefas B1: ciclo do semestre

Data: 15/12/2026. Status: aprovado em 15/12/2026.
Base: [spec.md](spec.md). Uma tarefa por vez: implementar → testar (saída resumida) → mostrar → commit com aprovação. Branch `b1-ciclo-do-semestre`, a partir do `a3-plano-salvo`.

| # | Tarefa | Pronto quando |
|---|---|---|
| T01 | **Banco:** migration que muda o CHECK de `attempts.source` para aceitar `3`; `AttemptSource.CYCLE`; `annotate-models.py` | testes de banco: `source = 3` aceito, `4` recusado |
| T02 | **Semestre atual e início do plano:** calendário pela instituição com datas aproximadas; o plano começa no semestre atual até a matrícula e no seguinte depois; em curso conta como feita nos pré-requisitos; `cycle` no `GET /me/plans/{id}` | testes com relógio fixo: antes, durante e entre semestres; com e sem calendário; passo pendente `enroll` 14 dias antes do início e `results` 14 dias antes do fim |
| T03 | **Matrícula:** `PUT …/terms/{term}/enrollment` com códigos ou `skip`; corrigir em curso | testes: confirma e cria tentativas `source = 3`; trancar sem tentativas; corrigir troca as em aberto; semestre que não é o atual 400; cadeira fora da estrutura ou já feita 400; plano de outro 404 |
| T04 | **Resultados:** `PUT …/terms/{term}/results`; conclui; formatura antes e depois; corrigir depois | testes: aprovado sai do plano, reprovado volta; horas de atividade; semestre concluído com `closed_at`; formatura antes e depois; corrigir recalcula |
| T05 | **"Seu histórico" e o ciclo:** `PUT …/history` mantém os semestres do ciclo | testes: trocar o histórico não apaga semestre em curso, concluído pelo ciclo nem trancado; histórico no ou depois do primeiro semestre do ciclo 400 |
| T06 | **Lembretes e matrícula na tela:** `TaskCard` no `/app` (fechar esconde por 3 dias), folha "Matrícula de …" com as cadeiras marcadas, adicionar e "Não vou cursar"; "datas aproximadas" | confirmar e trancar pela tela; o lembrete some e o plano muda (conferido local, computador e celular) |
| T07 | **"Como foi?" na tela:** folha com o resultado por cadeira e as horas; formatura antes e depois; semestre em curso e concluído na linha do tempo, com "corrigir resultados" | registrar e corrigir pela tela, vendo a formatura mudar (conferido local, computador e celular) |

T06 e T07 seguem o `06-processo-de-tela` (referências escolhidas antes, peça no `/ui`, conferência no Chrome e no celular).
