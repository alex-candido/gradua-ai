# Spec A3: plano salvo

Data: 14/12/2026. Status: em revisão (14/12/2026: o passo a passo só cria; a edição fica no `/app`).
Base: [01-produto.md](../../01-produto.md) (fluxos 0, 1, 3 e 6; seção 6.3), [02-modelo-conceitual.md](../../02-modelo-conceitual.md) (seção 2.1, termos da tela), [03-modelo-logico.md](../../03-modelo-logico.md) (blocos 3 e 4).

## 1. Objetivo

O plano criado no `/app/new` passa a ficar na conta, e não mais no navegador. O aluno abre o `/app` em qualquer aparelho, vê o plano, muda as preferências e ajusta cadeiras, e tudo fica salvo. Pode ter mais de um curso ao mesmo tempo (segunda graduação, dupla diplomação), cada um com o seu plano. Também pode baixar os seus dados e excluir a conta.

## 2. Escopo

**Entra**
- Tabelas: `enrollments`, `student_terms` e `attempts` (bloco 3), e `plans` e `plan_adjustments` (bloco 4), exatamente como no modelo lógico.
- Salvar o passo a passo na conta (fluxos 0 e 1), com um id para cada criação.
- Vários cursos ativos, cada um com o seu plano principal; trocar de curso no `/app`; "Adicionar outro curso"; "Encerrar este curso".
- `/app` lendo o plano da conta, com "Primeiros passos", a folha "Preferências" e a folha da cadeira (fixar, adiar, tirar do plano) (fluxo 3).
- Edição no próprio `/app`: histórico na folha "Seu histórico", preferências na folha "Preferências", curso na troca de curso. O passo a passo (`/app/new`) só cria.
- Conta (fluxo 6): baixar os dados e excluir a conta com tudo.
- Trazer para a conta, uma vez, o plano que já está no navegador (`gradua.plan`).

**Não entra**
- `official_transcripts` e o selo "conferido": parte E.
- `share_links` e o compartilhamento: parte D.
- Cenários e "E se?": parte C (a coluna `kind` existe, mas só o principal é usado).
- Aproveitar cadeiras de um curso no outro pelas equivalências: parte C (cada curso tem o seu histórico na A3).
- Semestre em curso, "Como foi?" e grade da semana: parte B.
- PDF e `.ics` do plano: o `.ics` precisa da grade (B) e o PDF sai junto com o cartão (D).

## 3. Banco

Uma migration por model, depois das da A2: `enrollments`, `student_terms`, `attempts`, `plans`, `plan_adjustments`. Exatamente como no modelo lógico, com enums em `SMALLINT`, CHECK e `COMMENT ON COLUMN`.

## 4. Do passo a passo para as tabelas

O rascunho do `/app/new` tem instituição, curso, estrutura, ingresso, cadeiras feitas, horas de atividades, trilha, carga e limite de cadeiras.

| Do rascunho | Vira |
|---|---|
| estrutura e ingresso | um `enrollments` ativo daquela estrutura (`curriculum_id`, `entry_term`) |
| cadeiras feitas | `attempts` aprovadas (`result = 0`, `source = 0`), cada uma num `student_terms` concluído |
| horas de atividades | `attempts` da atividade com `hours` |
| trilha, carga e limite | `plans` principal (`track_id`, `max_hours_per_term`, `max_components_per_term`) |

**Semestre de cada cadeira feita.** O rascunho não diz quando cada cadeira foi feita. Regra:
- a obrigatória vai para o semestre sugerido na estrutura, contado a partir do ingresso (6º semestre e ingresso 2024.1 → 2026.2);
- optativas, atividades e cadeiras sem semestre sugerido vão para o último semestre já terminado;
- nenhuma cadeira vai antes do ingresso nem depois do último semestre terminado.

Se ainda não há semestre terminado (ingresso no semestre atual), as cadeiras marcadas vão para o semestre de ingresso como `aproveitado` (`result = 3`).

"Semestre atual" segue o planejador de hoje (`Semester.after`): o plano começa no próximo semestre, e o último terminado é o anterior a ele.

## 5. Id de cada criação

- Ao entrar no `/app/new`, o site cria um UUID, e a URL passa a ser `/app/new/<id>/<passo>`. O `/app/start` antigo redireciona para o `/app/new`.
- O rascunho fica no `sessionStorage` com a chave desse id. Rascunhos de outros ids são apagados a cada entrada nova.
- Ao salvar, o id vira o `plans.public_id`. Salvar duas vezes com o mesmo id não duplica: a segunda vez atualiza.
- Id que já é de outro aluno é recusado com 409.

## 6. Vários cursos e salvar de novo

O aluno pode ter vários vínculos ativos, um por estrutura curricular, cada um com o seu plano principal. Na A3, a trajetória só vem do passo a passo (o ciclo do semestre, que grava fatos novos, é a parte B). Ao salvar:

- **Id já salvo** (folha "Seu histórico"): atualiza aquele plano, na mesma estrutura: substitui as cadeiras feitas e as preferências; os ajustes à mão continuam, menos os de cadeiras que agora estão feitas. Outra estrutura ou outro curso com um id já salvo responde 400: trocar de curso é "Encerrar este curso" + "Adicionar outro curso".
- **Id novo, numa estrutura em que o aluno não tem vínculo ativo:** nasce mais um vínculo, com o seu plano. Os outros cursos não mudam.
- **Id novo, numa estrutura em que o aluno já tem vínculo ativo:** a tela avisa ("Você já tem um plano de Ciência da Computação 2024.1. Substituir?") e, se o aluno confirmar, substitui aquele, como no primeiro caso. Sem confirmar, a API responde 409.
- **Encerrar este curso** (no `/app`): o vínculo fica `status = 2` e some da troca de curso. Na A3 não há como reabrir; o histórico continua guardado e vai no export.
- **Limite:** até 3 vínculos ativos por aluno; o quarto responde 400 ("encerre um curso antes").

## 7. Ajustes (fluxo 3)

| Ajuste | Regra | Planejador |
|---|---|---|
| Fixar no semestre | o semestre é futuro, dentro do plano; os pré-requisitos ficam a cargo do aluno, com um aviso | `add` |
| Adiar para não antes de | o semestre é futuro | `skip` |
| Tirar do plano | só optativa; as horas de optativas que faltam continuam contando | novo: a cadeira sai das candidatas |

- Um ajuste por cadeira. Ajustar de novo substitui, e "desfazer" apaga o ajuste.
- Os ajustes guardam o semestre absoluto (`2027.2`). O service converte para o número relativo que o planejador usa hoje.
- Ajuste para um semestre que já passou é ignorado no cálculo e aparece como "vencido" na folha da cadeira.

## 8. Plano do navegador

- Com login, sem nenhum plano na conta e com `gradua.plan` no `localStorage`, o `/app` mostra uma vez: "Encontramos um plano salvo neste navegador. Trazer para a sua conta?"
- Ao trazer, ou ao recusar, o `gradua.plan` é apagado (e também o `gradua.start` antigo).
- Depois da A3, o site não grava mais plano no `localStorage`.

## 9. Conta (fluxo 6)

- **Baixar meus dados:** um JSON com a conta, os aceites, os vínculos, os semestres, as cadeiras e os planos com ajustes. Sem hash de senha nem tokens.
- **Excluir a conta:** pede a senha, ou a palavra "EXCLUIR" para quem só entra pelo Google. Apaga tudo em cascata, encerra as sessões e grava em `audit_entries` uma linha sem dados pessoais. A ação não pode ser desfeita, e a tela diz isso.

## 10. API

| Método e rota | Acesso | Faz |
|---|---|---|
| `GET /api/v1/me/plans` | aluno | os cursos ativos: id do plano, instituição, curso, estrutura, % feito e formatura prevista |
| `GET /api/v1/me/plans/{publicId}` | aluno | um plano: as escolhas (curso, histórico, preferências, ajustes) e o `PlanView` calculado; 404 se não for do aluno |
| `PUT /api/v1/me/plans/{publicId}` | aluno | salva o passo a passo (seções 4 a 6); cria ou atualiza; `?replace=true` confirma a substituição da seção 6 |
| `PATCH /api/v1/me/plans/{publicId}` | aluno | muda as preferências (trilha, carga, limite) e devolve o plano recalculado |
| `POST /api/v1/me/plans/{publicId}/close` | aluno | encerra o curso daquele plano |
| `PUT /api/v1/me/plans/{publicId}/adjustments/{code}` | aluno | cria ou troca o ajuste da cadeira |
| `DELETE /api/v1/me/plans/{publicId}/adjustments/{code}` | aluno | desfaz o ajuste |
| `GET /api/v1/me/export` | aluno | baixa os dados em JSON |
| `DELETE /api/v1/me` | logado | exclui a conta (senha ou confirmação no corpo) |

O cálculo reaproveita o `CurriculumService.plan` do `GET /courses/{slug}/plan`, alimentado pelas tabelas em vez dos parâmetros da URL. O endpoint público continua igual, porque o passo a passo sem conta precisa dele.

## 11. Telas

- **`/app/new` (passo a passo):** só cria; usado na primeira vez e em "Adicionar outro curso". URL com o id (seção 5). "Salvar meu plano" chama o `PUT`; sem conta, abre o cadastro e salva logo depois de criar a conta. Quando vai substituir outro curso, mostra o aviso da seção 6 antes.
- **`/app` (Meu curso):** sem plano na conta, vai para o `/app/new` (ou mostra a oferta da seção 8). Com plano, abre o último curso aberto (guardado no navegador; na falta, o mais recente) e mostra:
  - **Troca de curso** no topo, só com mais de um curso: o nome do curso abre uma folha com os cursos ativos, "Adicionar outro curso" (abre o `/app/new`) e, no curso aberto, "Encerrar este curso".
  - **Primeiros passos:** um cartão que some quando tudo está feito ou quando o aluno o fecha:
    1. confira o próximo semestre;
    2. escolha a trilha (só se o curso tiver);
    3. confirme o e-mail.
  - **Folha "Preferências":** trilha, carga e limite, com o plano recalculado na hora.
  - **Folha "Seu histórico":** as cadeiras feitas e as horas de atividades, com a mesma lista do passo "O que já cursou"; salvar recalcula o plano. Não existe mais "Ajustar respostas".
  - **Folha da cadeira** (ao tocar numa cadeira do plano): fixar em…, adiar para…, tirar do plano (só optativa), desfazer o ajuste. A cadeira mostra uma marca quando tem ajuste.
- **Configurações → Conta:** "Baixar meus dados" e "Excluir conta", esta numa folha de confirmação.

Toda tela nova ou mudada segue o `06-processo-de-tela`.

## 12. Critérios de aceite

- Salvar o passo a passo cria o vínculo, os semestres concluídos, as tentativas aprovadas e o plano principal com o `public_id` da criação.
- As obrigatórias ficam no semestre da regra da seção 4. Ingresso no semestre atual grava `aproveitado`.
- Id já salvo com outra estrutura ou outro curso responde 400.
- Salvar de novo com o mesmo id não duplica nada: as cadeiras e as preferências são substituídas, e os ajustes de cadeiras ainda pendentes continuam.
- Id de outro aluno responde 409.
- Id novo em outra estrutura cria mais um vínculo ativo, sem mudar os outros.
- Id novo numa estrutura com vínculo ativo responde 409 sem `replace`, e substitui com `replace=true`.
- O quarto vínculo ativo responde 400. Encerrar um curso deixa o vínculo com `status = 2` e ele sai do `GET /me/plans`.
- `GET /me/plans/{id}` devolve o mesmo cálculo que o `GET /courses/{slug}/plan` com os mesmos dados.
- Fixar, adiar e tirar do plano mudam o cálculo. Tirar uma obrigatória do plano responde 400. Semestre passado responde 400.
- `PATCH /me/plans/{id}` com trilha de outra estrutura responde 400.
- Aluno não vê nem muda o plano de outro aluno (as rotas só existem em `/me`).
- O export não traz senha nem tokens.
- Excluir a conta apaga a conta, o aluno, os vínculos, os semestres, as tentativas e os planos, encerra as sessões e grava a auditoria. Senha errada responde 403.
- O plano do navegador é oferecido uma vez e o `localStorage` é limpo.

## 13. Testes

- **Banco (Testcontainers):** CHECKs, um vínculo ativo por estrutura (dois em estruturas diferentes passam), um principal por vínculo, cascata da exclusão.
- **Service:** a regra do semestre de cada cadeira (curso de 8 semestres, ingresso no meio do ano, ingresso no semestre atual); a conversão do semestre absoluto para o relativo; "tirar do plano" no planejador.
- **API:** os fluxos acima com sessão de aluno, como os testes de login da A2.

## 14. Decisões para conferir

1. **Semestre de cada cadeira feita:** vem da regra da seção 4, já que o passo a passo não pergunta quando cada cadeira foi feita.
2. **Ingresso no semestre atual:** as cadeiras marcadas ficam como `aproveitado`.
3. **Vários cursos:** até 3 ativos, um por estrutura, cada um com o seu histórico; aproveitar cadeiras entre eles fica para a parte C. Mudar de curso de verdade é "Encerrar este curso" + "Adicionar outro curso" na A3; a comparação por cenário é a parte C.
4. **Fixar sem os pré-requisitos:** é permitido, com aviso. A alternativa seria recusar com 400.
5. **Ajuste vencido:** fica guardado e é ignorado no cálculo, em vez de ser apagado sozinho.
6. **PDF e `.ics`:** saem da A3. O `.ics` vai para a parte B e o PDF para a parte D.
7. **Excluir pelo Google:** quem só entra pelo Google confirma digitando "EXCLUIR", em vez de reautenticar no Google.
8. **Plano do navegador:** é oferecido uma vez e depois apagado, mesmo se o aluno recusar.
9. **`/app` sem plano:** vai direto para o `/app/new`, sem uma tela vazia própria. Com vários, abre o último curso aberto.
10. **Política de privacidade:** precisa citar o histórico e o plano guardados, o export e a exclusão antes de a A3 ir ao ar.
11. **Passo a passo só cria (14/12):** editar pelo passo a passo obrigava a sair do `/app` para mudar pouco, deixava trocar de curso por dentro da edição e regravava o histórico inteiro, o que apagaria os fatos do ciclo do semestre (parte B). A edição passa para as folhas do `/app`, e a rota vira `/app/new`.
