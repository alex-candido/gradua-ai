# Spec B2: Minha semana

Data: 14/12/2026. Status: aprovado em 14/12/2026 (revisto na T01: o quadro de horários vem do `class-slots.csv`, não da migration). O quadro da UFC, seção 13 item 1, segue provisório até ser confirmado.
Base: [01-produto.md](../../01-produto.md) (grade da semana, decisão de 09/12), [05-ui-mapa.md](../../05-ui-mapa.md) (`/app/week`), [03-modelo-logico.md](../../03-modelo-logico.md) (`attempts`, `academic_terms`), [B1](../b1-ciclo-do-semestre/spec.md).

## 1. Objetivo

Depois de confirmar a matrícula, a aluna põe o horário de cada cadeira e vê a semana de aulas do semestre. O app avisa quando duas aulas se chocam e exporta as aulas para a agenda do celular (`.ics`) até o fim do semestre.

## 2. Escopo

**Entra:** horários das cadeiras do semestre em curso (dia, início, fim e sala por aula; professor por cadeira); colar o código do SIGAA (`24M12`) com prévia, uma cadeira ou vários de uma vez; aviso de choque de horário; a página `/app/<id>/week`; exportar `.ics`; o quadro de horários da instituição (UFC primeiro).

**Fica para depois:** horários de semestres planejados (só o semestre em curso tem grade); importar a grade direto do SIGAA; lembrete de aula; compartilhar a semana.

## 3. Banco

Duas tabelas novas e uma coluna nova, com uma migration por mudança:

### `class_meetings`: uma aula da semana de uma cadeira (novo)

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `attempt_id` | BIGINT | FK `attempts`, NOT NULL, ON DELETE CASCADE |
| `weekday` | SMALLINT | NOT NULL; `1` segunda a `6` sábado; CHECK 1–6 |
| `starts_at` | TIME | NOT NULL |
| `ends_at` | TIME | NOT NULL; CHECK `ends_at > starts_at` |
| `room` | VARCHAR(60) | opcional |
| `created_at`, `updated_at` | TIMESTAMPTZ | NOT NULL |

Índice em `attempt_id`. Choque de horário não é bloqueado no banco: o app avisa e a aluna decide.

### `attempts.teacher` (coluna nova)

`VARCHAR(120)`, opcional: o professor da cadeira no semestre.

### `class_slots`: o quadro de horários da instituição (novo)

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGINT | PK |
| `institution_id` | BIGINT | FK `institutions`, NOT NULL |
| `shift` | SMALLINT | NOT NULL; `0` manhã (M), `1` tarde (T), `2` noite (N) |
| `slot` | SMALLINT | NOT NULL; 1–6 |
| `starts_at`, `ends_at` | TIME | NOT NULL; CHECK `ends_at > starts_at` |

Único: (`institution_id`, `shift`, `slot`). O quadro vem do `class-slots.csv` (no código da API): na subida, depois da importação do catálogo, cada instituição do arquivo que existe e ainda não tem quadro ganha o seu. A migration não pode trazê-lo, porque as instituições só existem depois da importação. A UFC é a primeira (seção 13, item 1). Sem quadro cadastrado, colar o código do SIGAA não fica disponível; os horários à mão continuam.

## 4. O horário de uma cadeira

- Cada cadeira do semestre em curso pode ter várias aulas (dia, início, fim, sala) e um professor.
- **À mão:** escolher o dia e as horas de início e fim; sala opcional.
- **Colar do SIGAA:** `24M12` = dias `2` e `4` (segunda e quarta; no SIGAA, `2` é segunda e `7` é sábado), turno `M`, horários `1` e `2`. Horários seguidos do mesmo turno viram uma aula só (M1 + M2 = início do M1 até o fim do M2). Vários blocos separados por espaço (`24M12 6T34`) somam aulas.
- A prévia mostra o resultado ("segunda e quarta, 8h–10h") antes de salvar. Código que não segue o formato, ou horário que o quadro não tem, mostra o erro ali mesmo.
- **Vários de uma vez:** colar a lista do comprovante de matrícula; o app casa cada linha pelo código da cadeira (`CK0211 … 24M12`) e mostra o que casou e o que ficou de fora antes de salvar.
- Salvar troca todas as aulas daquela cadeira (não há edição aula a aula na API).

## 5. Choque de horário

Duas aulas no mesmo dia cujos intervalos se cruzam (`a.início < b.fim` e `b.início < a.fim`). A página avisa no topo ("Estrutura de Dados e Cálculo I se chocam na segunda, 8h–9h") e marca os dois blocos. Salvar continua permitido.

## 6. A página `/app/<id>/week`

- **Semestre em curso:** a grade da semana com os blocos de cada aula (cor da cadeira, sala embaixo) e a lista das cadeiras ainda sem horário, cada uma com "Adicionar".
- **Matrícula não confirmada:** o mesmo `TaskCard` do `/app` ("Confirme sua matrícula de …"), levando à folha da matrícula.
- **Sem nenhum horário:** convite "Adicionar horários" e "Colar do SIGAA".
- **Fora do período letivo** (o semestre em curso já terminou ou não há semestre em curso): mostra o próximo semestre do plano como prévia, sem grade.
- **Celular:** um dia por vez, com a faixa dos dias no topo (hoje destacado). **Computador:** a semana inteira em colunas; sábado só aparece se houver aula.

## 7. Exportar para a agenda

`GET …/week.ics` gera um calendário com cada aula repetida toda semana, de hoje (ou do início do semestre, o que for depois) até o fim do semestre (data do calendário ou aproximada), no fuso da instituição (`America/Fortaleza` na UFC). Título = nome da cadeira; local = sala; descrição = código e professor. Sem horário cadastrado, o botão não aparece.

## 8. API

| Método e rota | Acesso | Faz |
|---|---|---|
| `GET /api/v1/me/plans/{id}/week` | aluno | semestre em curso (ou o próximo do plano, como prévia), cadeiras com aulas e professor, choques |
| `PUT /api/v1/me/plans/{id}/week/{code}` | aluno | troca as aulas e o professor de uma cadeira do semestre em curso |
| `PUT /api/v1/me/plans/{id}/week` | aluno | vários de uma vez: lista de `{code, meetings, teacher}`; casa só as cadeiras do semestre em curso |
| `GET /api/v1/me/plans/{id}/week.ics` | aluno | o arquivo `.ics` |
| `GET /api/v1/institutions/{slug}` | público | ganha `classSlots` (o quadro de horários), para a prévia do código do SIGAA |

A conversão do código do SIGAA acontece no navegador (prévia na hora); a API recebe dia, início e fim. Regras: cadeira fora do semestre em curso 400; dia fora de 1–6, fim antes do início ou mais de 12 aulas por cadeira 400; plano de outro aluno 404.

## 9. Telas

Toda tela nova segue o `06-processo-de-tela`: referências escolhidas antes, peças no `/ui` (`WeekGrid`, `ScheduleInput`, `PendingSchedules`, folha `ScheduleSheet`), conferência no Chrome e no celular.

## 10. Critérios de aceite

- Com a matrícula confirmada, a aluna põe o horário de uma cadeira à mão ou colando `24M12`, e a aula aparece na grade.
- A prévia do código do SIGAA mostra dias e horas antes de salvar; código inválido mostra o erro.
- Colar a lista do comprovante preenche as cadeiras que casarem e diz quais ficaram de fora.
- Duas aulas que se cruzam aparecem marcadas, com o aviso no topo.
- O `.ics` abre na agenda com as aulas toda semana até o fim do semestre.
- Sem matrícula confirmada, a página leva à confirmação; fora do período, mostra a prévia do próximo semestre.
- Corrigir a matrícula (B1) e tirar uma cadeira apaga as aulas dela.

## 11. Testes

- **Front (unidade):** conversão do código do SIGAA (um bloco, vários blocos, horários seguidos e separados, inválidos) e detecção de choque.
- **API:** salvar e trocar aulas, vários de uma vez, choques no `GET`, `.ics` (quantidade de eventos e fim da repetição), cadeira fora do semestre 400, outro aluno 404, com relógio fixo.

## 12. Fora do banco

Nada de serviço externo: o `.ics` é gerado pela API, sem biblioteca nova se o formato simples bastar (`VEVENT` com `RRULE:FREQ=WEEKLY;UNTIL=…`).

## 13. Decisões para conferir

1. **Quadro de horários da UFC:** não achei a tabela oficial pública (o manual do SIGAA da UFC deu 404, e cada universidade usa minutos diferentes). O `class-slots.csv` traz o quadro abaixo, que precisa da sua confirmação ou correção:
   - manhã: M1 08:00–09:00, M2 09:00–10:00, M3 10:00–11:00, M4 11:00–12:00, M5 12:00–13:00
   - tarde: T1 13:30–14:30, T2 14:30–15:30, T3 15:30–16:30, T4 16:30–17:30, T5 17:30–18:30, T6 18:30–19:30
   - noite: N1 18:00–19:00, N2 19:00–20:00, N3 20:00–21:00, N4 21:00–22:00
2. **Só o semestre em curso tem grade:** semestres planejados não têm horários (eles ainda não existem no SIGAA).
3. **Choque só avisa:** não impede salvar.
4. **Sábado:** aceito; a coluna só aparece se houver aula.
5. **Corrigir a matrícula apaga as aulas** das cadeiras que saíram (vem junto, pela tentativa apagada).
