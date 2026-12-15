# Spec B1: ciclo do semestre

Data: 15/12/2026. Status: aprovado em 15/12/2026.
Base: [01-produto.md](../../01-produto.md) (pilar 3, fluxo 2), [03-modelo-logico.md](../../03-modelo-logico.md) (`academic_terms`, `student_terms`, `attempts`), [A3](../a3-plano-salvo/spec.md).

## 1. Objetivo

O plano acompanha o semestre de verdade: no início, a aluna diz em que se matriculou; no fim, diz como foi. O plano se recalcula com o que aconteceu e mostra o que mudou na formatura. O site lembra as duas coisas na hora certa.

## 2. Escopo

**Entra:** semestre atual pelo calendário (com datas aproximadas quando a instituição não tem o semestre cadastrado); "Em que você se matriculou?" (confirmar, corrigir ou trancar o semestre); "Como foi?" (aprovado, reprovado ou trancado por cadeira, mais as horas de atividades); o que mudou na formatura; corrigir o resultado depois; lembretes no `/app`; o semestre em curso na linha do tempo.

**Fica para depois:** Minha semana, horários e `.ics` (B2); lembrete por e-mail; cenários (C); histórico importado (E).

## 3. Banco

Sem tabela nova. Uma migration muda o CHECK de `attempts.source` para aceitar `3` = registrado no ciclo do semestre, e o modelo lógico ganha esse valor.

## 4. Semestre atual

- **Calendário:** as datas vêm de `academic_terms` (instituição do curso + código). Sem o semestre cadastrado, valem as **datas aproximadas**: `.1` de 01/03 a 15/07 e `.2` de 01/08 a 15/12; a tela diz "datas aproximadas".
- **Semestre atual** = o semestre cujo período contém hoje; entre dois semestres, o próximo a começar.
- **Onde o plano começa:** hoje começa sempre no semestre seguinte ao mês atual (`Semester.after`). Passa a começar no semestre atual enquanto ele não foi confirmado; confirmado (em curso), o plano começa no seguinte, e as cadeiras em curso contam como feitas para os pré-requisitos do plano (supõe aprovação até o "Como foi?").

## 5. Início: "Em que você se matriculou?"

- Abre a partir de **14 dias antes do início** do semestre atual, se ele ainda não existe em `student_terms`.
- Mostra as cadeiras que o plano pôs nesse semestre, já marcadas. A aluna desmarca o que não pegou e adiciona outras disponíveis (as mesmas do "adicionar" do planejador). Confirmar cria o `student_term` com `status = 0` (em curso) e uma tentativa por cadeira, com `result` nulo e `source = 3`.
- **"Não vou cursar este semestre":** cria o `student_term` com `status = 2` (trancado), sem tentativas. O plano começa no seguinte.
- Pode corrigir a matrícula enquanto o semestre está em curso (troca as tentativas em aberto).

## 6. Fim: "Como foi?"

- Abre a partir de **14 dias antes do fim** do semestre em curso e continua até a aluna responder, mesmo depois do fim.
- Para cada cadeira: aprovado, reprovado ou trancado. Atividade: as horas cumpridas (vazio = a carga da cadeira).
- Salvar grava os resultados, deixa o semestre `status = 1` (concluído) com `closed_at` e devolve o plano recalculado com a formatura **antes e depois** ("a formatura passou de 2030.1 para 2030.2", ou "continua em 2030.1").
- **Corrigir depois:** o semestre concluído abre de novo pelo mesmo formulário, na linha do tempo; salvar troca os resultados e recalcula.
- Reprovada ou trancada volta para o plano num semestre seguinte, como hoje.

## 7. Lembretes no site

- No `/app`, um `TaskCard` acima do plano: "Confirme sua matrícula de 2027.1" (início) ou "Como foi 2027.1?" (fim). A ação abre a folha do passo.
- Fechar o lembrete esconde por 3 dias; ele volta até a aluna responder.
- Com vários cursos, cada curso tem os seus lembretes.

## 8. "Seu histórico" (A3) e o ciclo

A folha "Seu histórico" troca só o histórico inicial. Os semestres do ciclo (com tentativas `source = 3`, ou trancados) ficam como estão; o histórico inicial não pode ter semestre igual ou depois do primeiro semestre do ciclo.

## 9. API

| Método e rota | Acesso | Faz |
|---|---|---|
| `GET /api/v1/me/plans/{id}` | aluno | ganha `cycle`: semestre atual, datas (e se são aproximadas), passo pendente (`enroll`, `results` ou nenhum) e o semestre em curso com as tentativas |
| `PUT /api/v1/me/plans/{id}/terms/{term}/enrollment` | aluno | confirma ou corrige a matrícula: lista de códigos, ou `{"skip": true}` para trancar |
| `PUT /api/v1/me/plans/{id}/terms/{term}/results` | aluno | resultados por cadeira e horas; conclui o semestre; devolve o plano e a formatura antes e depois |

Regras: só o semestre atual aceita matrícula; resultados só em semestre em curso ou concluído; cadeira fora da estrutura ou já feita 400.

## 10. Telas

- **`/app`:** `TaskCard` do lembrete; o semestre em curso na linha do tempo com a marca "em curso"; o semestre concluído com "corrigir resultados".
- **Folha "Matrícula de 2027.1"** e **folha "Como foi 2027.1?"**, por baixo no celular, com o resultado da formatura no fim.

Toda tela nova ou mudada segue o `06-processo-de-tela`.

## 11. Critérios de aceite

- Sem o semestre no calendário, valem as datas aproximadas, e a tela diz isso.
- O lembrete de matrícula aparece 14 dias antes do início e some depois de confirmar ou trancar.
- Confirmar cria o semestre em curso com as cadeiras marcadas; o plano passa a começar no semestre seguinte e conta as em curso para os pré-requisitos.
- O lembrete "Como foi?" aparece 14 dias antes do fim e fica até responder.
- Salvar os resultados conclui o semestre e devolve a formatura antes e depois; reprovada volta para o plano.
- Corrigir um resultado recalcula o plano.
- "Seu histórico" não apaga semestres do ciclo.
- Matrícula fora do semestre atual responde 400; plano de outro aluno 404.

## 12. Testes

- **Service:** semestre atual pelo calendário e pelas datas aproximadas (antes, durante, entre semestres); onde o plano começa antes e depois de confirmar; formatura antes e depois.
- **API:** matrícula, trancar, resultados, corrigir, histórico sem apagar o ciclo, com sessão de aluno e relógio fixo.

## 13. Decisões para conferir

1. **Em curso conta como feita no plano:** o plano supõe aprovação das cadeiras em curso até o "Como foi?". A alternativa seria planejar como se reprovasse, o que deixaria o plano pessimista.
2. **14 dias:** os dois lembretes abrem 14 dias antes do início e do fim.
3. **Datas aproximadas:** `.1` de 01/03 a 15/07 e `.2` de 01/08 a 15/12, quando o semestre não está no calendário.
4. **Semestre não confirmado que passou:** fica sem registro; o plano segue do semestre atual, sem perguntar do que passou.
5. **Fechar o lembrete:** esconde por 3 dias, guardado no navegador.
6. **`source = 3`:** separa o que veio do ciclo do histórico inicial, para a folha "Seu histórico" não apagar o ciclo.
