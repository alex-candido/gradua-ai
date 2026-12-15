# Tarefas B2: Minha semana

Data: 14/12/2026. Status: aprovado em 14/12/2026.
Base: [spec.md](spec.md). Uma tarefa por vez: implementar → testar (saída resumida) → mostrar → commit com aprovação. Branch `b2-minha-semana`, a partir do `b1-ciclo-do-semestre`.

| # | Tarefa | Pronto quando |
|---|---|---|
| T01 | **Banco:** migrations de `class_slots` (com o quadro provisório da UFC), `class_meetings` e `attempts.teacher`; models; `annotate-models.py` | testes de banco: CHECKs de dia, turno, horário e fim depois do início; apagar a tentativa apaga as aulas |
| T02 | **Quadro de horários na API:** `classSlots` no `GET /institutions/{slug}` | teste: a UFC traz os horários por turno; instituição sem quadro traz lista vazia |
| T03 | **Ler a semana:** `GET …/week` com o semestre em curso (ou a prévia do próximo), cadeiras, aulas, professor e choques | testes com relógio fixo: em curso, sem matrícula, fora do período; choque entre duas aulas; plano de outro 404 |
| T04 | **Salvar horários:** `PUT …/week/{code}` e `PUT …/week` (vários de uma vez) | testes: salvar e trocar as aulas de uma cadeira; vários de uma vez casam só as do semestre; cadeira fora do semestre 400; dia, horas ou quantidade inválidos 400; corrigir a matrícula apaga as aulas da cadeira que saiu |
| T05 | **Exportar:** `GET …/week.ics` | testes: um evento semanal por aula, fuso da instituição, repetição até o fim do semestre; sem aulas, 404 |
| T06 | **Código do SIGAA e choque no navegador:** conversão de `24M12` (vários blocos, horários seguidos viram uma aula) e detecção de choque, em funções puras | testes de unidade no front com `bun test` (já vem no bun, sem dependência nova): blocos, turnos, inválidos, horário fora do quadro, choque |
| T07 | **Tela da semana:** `/app/<id>/week` com `WeekGrid` e `PendingSchedules`; estados sem matrícula, sem horários e fora do período; dia a dia no celular | conferido local, computador e celular |
| T08 | **Folha do horário:** `ScheduleSheet` com `ScheduleInput` (à mão ou colar com prévia), professor, editar e remover; colar a lista do comprovante; exportar | pôr, trocar e remover horários pela tela, ver o choque e baixar o `.ics` (conferido local, computador e celular) |

T07 e T08 seguem o `06-processo-de-tela` (referências escolhidas antes, peças no `/ui`, conferência no Chrome e no celular).
