# Tarefas A3: plano salvo

Data: 14/12/2026. Status: aprovado (14/12/2026).
Base: [spec.md](spec.md). Uma tarefa por vez: implementar → testar (saída resumida) → mostrar → commit com aprovação. Branch `a3-plano-salvo`.

| # | Tarefa | Pronto quando |
|---|---|---|
| T01 | **Banco da trajetória:** migrations, entidades e repositories de `enrollments`, `student_terms` e `attempts` | testes de banco: um vínculo ativo por estrutura (dois em estruturas diferentes passam); `closed_at` só com `status <> 0`; código do semestre fora de `AAAA.P` recusado; tentativa única por semestre e cadeira; cascata a partir de `students` |
| T02 | **Banco do plano:** migrations, entidades e repositories de `plans` e `plan_adjustments` | testes de banco: um principal por vínculo; `source_plan_id` e `target_curriculum_id` só em cenário; `term` obrigatório para fixar e adiar e nulo para tirar; um ajuste por cadeira; cascata a partir de `enrollments` |
| T03 | **Salvar o passo a passo:** service que monta vínculo, semestres, tentativas e plano (spec, seções 4 a 6); `PUT /me/plans/{publicId}` e `POST /me/plans/{publicId}/close` | testes: obrigatória no semestre da regra; optativa e atividade no último terminado; ingresso no semestre atual grava `aproveitado`; mesmo id não duplica e mantém os ajustes pendentes; id de outro aluno 409; id novo em outra estrutura cria mais um vínculo; mesma estrutura 409 sem `replace` e substitui com ele; quarto vínculo ativo 400; encerrar deixa `status = 2` |
| T04 | **Planos da conta:** `GET /me/plans` (lista), `GET /me/plans/{id}` (escolhas + `PlanView`) e `PATCH /me/plans/{id}` (preferências), reaproveitando o `CurriculumService.plan` | testes: mesmo cálculo do `GET /courses/{slug}/plan` com os mesmos dados; plano de outro aluno 404; lista só com os ativos; trilha de outra estrutura 400; sem login 401 |
| T05 | **Ajustes:** `PUT` e `DELETE /me/plans/{id}/adjustments/{code}`; conversão do semestre absoluto para o relativo; "tirar do plano" no planejador | testes: fixar, adiar e tirar mudam o cálculo; tirar obrigatória 400; semestre passado 400; ajuste vencido ignorado no cálculo; desfazer volta ao cálculo anterior |
| T06 | **Conta:** `GET /me/export` e `DELETE /me` | testes: export sem senha nem tokens; exclusão apaga tudo em cascata, encerra as sessões e grava a auditoria; senha errada 403; só Google com "EXCLUIR" |
| T07 | **Passo a passo salvando na conta:** URL `/app/start/<id>/<passo>`, rascunho por id, "Salvar meu plano" pelo `PUT` (também logo depois do cadastro), aviso de substituição da mesma estrutura, "Ajustar respostas" montado da conta | criar, salvar, ajustar respostas e salvar de novo pela tela, sem duplicar (conferido local, computador e celular) |
| T08 | **Meu curso pela conta:** `/app` lendo os planos da conta; troca de curso, "Adicionar outro curso" e "Encerrar este curso"; sem plano vai ao `/app/start`; oferta do plano do navegador; "Primeiros passos"; folha "Preferências"; fim do plano no `localStorage` | trocar trilha, carga e limite recalcula e fica salvo depois de recarregar e em outro navegador; com dois cursos, trocar entre eles e encerrar um (conferido local, computador e celular) |
| T09 | **Folha da cadeira:** fixar em…, adiar para…, tirar do plano, desfazer; marca de ajuste na cadeira | cada ajuste muda o plano e continua depois de recarregar (conferido local, computador e celular) |
| T10 | **Configurações → Conta:** "Baixar meus dados" e "Excluir conta" com folha de confirmação | baixar o JSON e excluir uma conta descartável pela tela (conferido local) |

T07 a T10 seguem o `06-processo-de-tela` (referências escolhidas antes, peça no `/ui`, conferência no Chrome e no celular).
