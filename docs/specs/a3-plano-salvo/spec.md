# Spec A3: plano salvo

Data: 14/12/2026. Status: aprovado em 14/12/2026 (15/12/2026: excluir a conta vira arquivar, com 30 dias para resgatar). Mudanças de 14/12/2026: o passo a passo só cria; a edição fica no `/app`; o id do plano vai na URL do `/app`; o rascunho do passo a passo fica na API.
Base: [01-produto.md](../../01-produto.md) (fluxos 0, 1, 3 e 6; seção 6.3), [02-modelo-conceitual.md](../../02-modelo-conceitual.md) (seção 2.1, termos da tela), [03-modelo-logico.md](../../03-modelo-logico.md) (blocos 3 e 4).

## 1. Objetivo

O plano criado no `/app/new` passa a ficar na conta, e não mais no navegador. O aluno abre o `/app` em qualquer aparelho, vê o plano, muda as preferências e ajusta cadeiras, e tudo fica salvo. Pode ter mais de um curso ao mesmo tempo (segunda graduação, dupla diplomação), cada um com o seu plano. Também pode baixar os seus dados e excluir a conta.

## 2. Escopo

**Entra**
- Tabelas: `enrollments`, `student_terms` e `attempts` (bloco 3), e `plans` e `plan_adjustments` (bloco 4), exatamente como no modelo lógico.
- Rascunho na API: o passo a passo grava curso, histórico e preferências desde a escolha do curso, mesmo sem conta; "Salvar meu plano" dá dono ao rascunho (fluxos 0 e 1). A API gera todos os ids.
- Admin → Tarefas: "Apagar rascunhos abandonados", por botão, sem rotina automática.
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

O rascunho (14/12) entra em migrations novas, sem editar as já commitadas: uma que muda `enrollments` (`student_id` pode ser nulo, `status = 3` rascunho, `draft_token_hash`, os CHECKs e os índices do modelo lógico) e uma de seed com o privilégio `tasks:run` para `ROLE_ADMIN` e `ROLE_SUPERUSER`. A conta arquivada (15/12) entra numa migration nova que muda `users` (`archived_at`).

## 4. Do passo a passo para as tabelas

O passo a passo pergunta curso, estrutura, ingresso, cadeiras feitas, horas de atividades, trilha, carga e limite de cadeiras. Cada resposta é gravada no rascunho (seção 5) assim que o aluno avança de passo.

| Do passo a passo | Vira |
|---|---|
| estrutura e ingresso | um `enrollments` em rascunho daquela estrutura (`curriculum_id`, `entry_term`, `status = 3`) |
| cadeiras feitas | `attempts` aprovadas (`result = 0`, `source = 0`), cada uma num `student_terms` concluído |
| horas de atividades | `attempts` da atividade com `hours` |
| trilha, carga e limite | `plans` principal (`track_id`, `max_hours_per_term`, `max_components_per_term`) |

**Semestre de cada cadeira feita.** O rascunho não diz quando cada cadeira foi feita. Regra:
- a obrigatória vai para o semestre sugerido na estrutura, contado a partir do ingresso (6º semestre e ingresso 2024.1 → 2026.2);
- optativas, atividades e cadeiras sem semestre sugerido vão para o último semestre já terminado;
- nenhuma cadeira vai antes do ingresso nem depois do último semestre terminado.

Se ainda não há semestre terminado (ingresso no semestre atual), as cadeiras marcadas vão para o semestre de ingresso como `aproveitado` (`result = 3`).

"Semestre atual" segue o planejador de hoje (`Semester.after`): o plano começa no próximo semestre, e o último terminado é o anterior a ele.

## 5. Rascunho na API

- **Nasce** quando o aluno escolhe o curso no passo a passo: `POST /api/v1/public/drafts` cria o vínculo em rascunho e o plano principal, e devolve o `public_id` do plano. O navegador nunca gera id.
- **Dono:** com login, o rascunho já nasce com o aluno. Sem login, a API entrega o cookie `gradua_draft` (HttpOnly, Secure, SameSite=Lax) com um token aleatório do navegador e guarda só o hash. Só quem tem o cookie ou é o aluno dono lê e muda o rascunho; outro navegador recebe 404.
- **Cada passo** grava com `PATCH /api/v1/public/drafts/{id}`: curso e estrutura (enquanto é rascunho, pode trocar), ingresso, cadeiras feitas, horas de atividades e preferências. Trocar de estrutura apaga o histórico marcado, que é de outra matriz.
- **A URL** do passo a passo tem só o passo: `/app/new/<passo>`. O id do rascunho fica na aba (`sessionStorage`); recarregar continua o mesmo rascunho, buscando as respostas na API. O `/app/start` antigo redireciona para o `/app/new`. Entrar no `/app/new` sem passo começa um rascunho novo.
- **O resultado** vem do `GET /api/v1/public/drafts/{id}`: as respostas e o `PlanView` calculado pela API.
- **Limite:** até 20 rascunhos criados por hora pelo mesmo navegador; acima disso, 429.
- **Abandonado:** fica no banco sem dado pessoal. Não aparece em "Meu curso" nem conta no limite de cursos.

## 6. Salvar meu plano e vários cursos

O aluno pode ter vários vínculos ativos, um por estrutura curricular, cada um com o seu plano principal. "Salvar meu plano" chama `POST /api/v1/me/drafts/{id}/save` (sem conta, abre o cadastro e salva logo depois). Nada é copiado: o mesmo vínculo ganha o aluno e vira ativo (`status = 0`, `draft_token_hash` nulo), e o mesmo id passa a abrir `/app/<id>`.

- **Estrutura em que o aluno não tem vínculo ativo:** o rascunho vira mais um curso. Os outros não mudam.
- **Estrutura em que o aluno já tem vínculo ativo:** a tela avisa ("Você já tem um plano de Ciência da Computação 2024.1. Substituir?"). Sem confirmar, a API responde 409. Com `?replace=true`, o vínculo antigo é encerrado (`status = 2`) e o rascunho vira o ativo.
- **Rascunho que já foi salvo** (salvar duas vezes): responde com o mesmo id, sem duplicar.
- **Seu histórico, depois de salvo:** `PUT /api/v1/me/plans/{id}/history` troca só as cadeiras feitas e as horas de atividades; os ajustes continuam, menos os de cadeiras que agora estão feitas. Curso e estrutura não mudam: trocar de curso é "Encerrar este curso" + "Adicionar outro curso".
- **Encerrar este curso** (no `/app`): o vínculo fica `status = 2` e some da troca de curso. Na A3 não há como reabrir; o histórico continua guardado e vai no export.
- **Limite:** até 3 vínculos ativos por aluno; salvar o quarto responde 400 ("encerre um curso antes").

## 6.1 Tarefas do admin

- Página **Admin → Tarefas**, para quem tem `tasks:run`. Cada tarefa é um cartão com o que faz, quantos itens vai afetar e um botão que pede confirmação.
- Primeira tarefa: **"Apagar rascunhos abandonados"**: apaga os vínculos com `status = 3` e `updated_at` há mais de 30 dias, com tudo abaixo deles em cascata.
- `GET /api/v1/admin/tasks` lista as tarefas com a contagem; `POST /api/v1/admin/tasks/purge-drafts` executa e devolve quantos apagou.
- Segunda tarefa (15/12): **"Apagar contas arquivadas"**: apaga as contas com `archived_at` há mais de 30 dias, com tudo abaixo delas em cascata (seção 9). `POST /api/v1/admin/tasks/purge-accounts`.
- Cada execução grava em `audit_entries` (`tasks:purge-drafts` ou `tasks:purge-accounts`, `details` com o total e o prazo, sem dados pessoais).
- Não há rotina automática: a tarefa só roda pelo botão.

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
- Trazer cria um rascunho na API com as respostas do navegador e o salva na conta, pelas mesmas rotas da seção 5 e 6.
- Ao trazer, ou ao recusar, o `gradua.plan` é apagado (e também o `gradua.start` antigo).
- Depois da A3, o site não grava mais plano no `localStorage`.

## 9. Conta (fluxo 6)

- **Baixar meus dados:** um JSON com a conta, os aceites, os vínculos, os semestres, as cadeiras e os planos com ajustes. Sem hash de senha nem tokens.
- **Excluir a conta (15/12: arquiva, com 30 dias para resgatar):** pede a senha, ou a palavra "EXCLUIR" para quem só entra pelo Google. A conta não é apagada na hora: recebe `archived_at`, as sessões são encerradas e `audit_entries` ganha uma linha sem dados pessoais (`account.archived`). Os dados ficam como estão, sem aparecer para ninguém.
- **Resgatar:** entrar de novo (senha ou Google) nos 30 dias funciona, mas a conta só mostra o aviso "Sua conta será excluída em N dias", com "Manter minha conta" e "Sair". Até a pessoa escolher, as rotas `/me` (fora `GET /me`, o resgate e o sair) respondem 403 `account.archived`. "Manter minha conta" limpa `archived_at` e grava `account.restored`.
- **Apagar de vez:** depois dos 30 dias, a tarefa manual "Apagar contas arquivadas" (seção 6.1) apaga a conta e tudo em cascata. Até lá o e-mail continua ocupado: cadastrar de novo com ele responde que o e-mail já tem conta, e entrar leva ao aviso de resgate.
- A conta do superusuário não pode ser excluída. A tela de excluir diz que a conta é apagada de vez depois de 30 dias e que, até lá, basta entrar para mantê-la.

## 10. API

| Método e rota | Acesso | Faz |
|---|---|---|
| `POST /api/v1/public/drafts` | qualquer um | cria o rascunho com curso e estrutura; devolve o id e, sem login, o cookie (seção 5) |
| `GET /api/v1/public/drafts/{id}` | dono do rascunho | as respostas e o `PlanView` calculado |
| `PATCH /api/v1/public/drafts/{id}` | dono do rascunho | grava as respostas de um passo |
| `POST /api/v1/me/drafts/{id}/save` | aluno | o rascunho vira curso da conta (seção 6); `?replace=true` confirma a substituição |
| `GET /api/v1/admin/tasks` | `tasks:run` | as tarefas manuais com a contagem do que vão afetar |
| `POST /api/v1/admin/tasks/purge-drafts` | `tasks:run` | apaga os rascunhos abandonados (seção 6.1) |
| `GET /api/v1/me/plans` | aluno | os cursos ativos: id do plano, instituição, curso, estrutura, % feito e formatura prevista |
| `GET /api/v1/me/plans/{publicId}` | aluno | um plano: as escolhas (curso, histórico, preferências, ajustes) e o `PlanView` calculado; 404 se não for do aluno |
| `PUT /api/v1/me/plans/{publicId}/history` | aluno | troca as cadeiras feitas e as horas de atividades (seção 6) |
| `PATCH /api/v1/me/plans/{publicId}` | aluno | muda as preferências (trilha, carga, limite) e devolve o plano recalculado |
| `POST /api/v1/me/plans/{publicId}/close` | aluno | encerra o curso daquele plano |
| `PUT /api/v1/me/plans/{publicId}/adjustments/{code}` | aluno | cria ou troca o ajuste da cadeira |
| `DELETE /api/v1/me/plans/{publicId}/adjustments/{code}` | aluno | desfaz o ajuste |
| `GET /api/v1/me/export` | aluno | baixa os dados em JSON |
| `DELETE /api/v1/me` | logado | arquiva a conta (senha ou confirmação no corpo) e encerra as sessões |
| `POST /api/v1/me/restore` | logado, conta arquivada | resgata a conta |
| `POST /api/v1/admin/tasks/purge-accounts` | `tasks:run` | apaga as contas arquivadas há mais de 30 dias (seção 6.1) |

O cálculo reaproveita o `CurriculumService.plan` do `GET /courses/{slug}/plan`, alimentado pelas tabelas em vez dos parâmetros da URL. O endpoint público continua igual, porque o passo a passo sem conta precisa dele.

## 11. Telas

- **`/app/new` (passo a passo):** só cria; usado na primeira vez e em "Adicionar outro curso". Grava no rascunho a cada passo (seção 5). "Salvar meu plano" chama o `save`; sem conta, abre o cadastro e salva logo depois de criar a conta. Quando vai substituir outro curso, mostra o aviso da seção 6 antes.
- **Endereços do `/app`:** cada curso tem o seu: `/app/<public_id>` (Meu curso) e `/app/<public_id>/week` (Minha semana). Trocar de curso troca o endereço. `/app` sozinho redireciona para o último curso aberto (lembrado no navegador; na falta, o mais recente); sem plano, vai para o `/app/new` (ou mostra a oferta da seção 8). Id de outro aluno ou de curso encerrado volta para `/app`. Depois de salvar no `/app/new`, abre `/app/<public_id>` do plano salvo.
- **`/app/<public_id>` (Meu curso)** mostra:
  - **Troca de curso** no topo, só com mais de um curso: o nome do curso abre uma folha com os cursos ativos, "Adicionar outro curso" (abre o `/app/new`) e, no curso aberto, "Encerrar este curso".
  - **Primeiros passos:** um cartão que some quando tudo está feito ou quando o aluno o fecha:
    1. confira o próximo semestre;
    2. escolha a trilha (só se o curso tiver);
    3. confirme o e-mail.
  - **Folha "Preferências":** trilha, carga e limite, com o plano recalculado na hora.
  - **Folha "Seu histórico":** as cadeiras feitas e as horas de atividades, com a mesma lista do passo "O que já cursou"; salva pelo `PUT …/history` e recalcula o plano. Não existe mais "Ajustar respostas".
  - **Folha da cadeira** (ao tocar numa cadeira do plano): fixar em…, adiar para…, tirar do plano (só optativa), desfazer o ajuste. A cadeira mostra uma marca quando tem ajuste.
- **Admin → Tarefas:** os cartões da seção 6.1, com confirmação antes de executar.
- **Configurações → Conta:** "Baixar meus dados" e "Excluir conta", esta numa folha de confirmação que explica os 30 dias.
- **Aviso de conta arquivada:** depois de entrar numa conta arquivada, um aviso que não fecha sozinho, com os dias que faltam, "Manter minha conta" e "Sair".

Toda tela nova ou mudada segue o `06-processo-de-tela`.

## 12. Critérios de aceite

- Escolher o curso cria o rascunho (vínculo `status = 3` + plano principal) com id gerado pela API; sem login, com `student_id` nulo e o hash do cookie.
- Cada passo grava no mesmo rascunho; as obrigatórias ficam no semestre da regra da seção 4, e ingresso no semestre atual grava `aproveitado`.
- Outro navegador, sem o cookie e sem ser o dono, recebe 404 no rascunho. O 21º rascunho na mesma hora recebe 429.
- Salvar dá o aluno ao mesmo vínculo e o deixa ativo, sem copiar; salvar de novo devolve o mesmo id.
- Salvar numa estrutura com vínculo ativo responde 409 sem `replace`; com `replace=true`, encerra o antigo.
- `PUT …/history` troca só as cadeiras feitas e as horas, mantendo os ajustes de cadeiras pendentes.
- Rascunho não aparece no `GET /me/plans` nem conta no limite de 3.
- A tarefa apaga só rascunhos parados há mais de 30 dias, com cascata, e grava a auditoria; sem `tasks:run` responde 403.
- O quarto vínculo ativo responde 400. Encerrar um curso deixa o vínculo com `status = 2` e ele sai do `GET /me/plans`.
- `GET /me/plans/{id}` devolve o mesmo cálculo que o `GET /courses/{slug}/plan` com os mesmos dados.
- Fixar, adiar e tirar do plano mudam o cálculo. Tirar uma obrigatória do plano responde 400. Semestre passado responde 400.
- `PATCH /me/plans/{id}` com trilha de outra estrutura responde 400.
- Aluno não vê nem muda o plano de outro aluno (as rotas só existem em `/me`).
- O export não traz senha nem tokens.
- Excluir a conta a arquiva (`archived_at`), encerra as sessões e grava a auditoria, sem apagar nada. Senha errada responde 403.
- Entrar numa conta arquivada funciona, mas as rotas `/me` fora `GET /me`, o resgate e o sair respondem 403 até "Manter minha conta"; resgatar limpa `archived_at`.
- A tarefa "Apagar contas arquivadas" apaga só as arquivadas há mais de 30 dias, com o aluno, os vínculos, os semestres, as tentativas e os planos em cascata, e grava a auditoria; as recentes e as ativas ficam.
- O plano do navegador é oferecido uma vez e o `localStorage` é limpo.

## 13. Testes

- **Banco (Testcontainers):** CHECKs (inclusive os do rascunho: sem aluno só com `status = 3` e com hash), um vínculo ativo por estrutura (dois em estruturas diferentes passam), um principal por vínculo, cascata da exclusão.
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
10. **Política de privacidade:** precisa citar o histórico e o plano guardados, o export e a exclusão (com os 30 dias para resgatar) antes de a A3 ir ao ar.
11. **Passo a passo só cria (14/12):** editar pelo passo a passo obrigava a sair do `/app` para mudar pouco, deixava trocar de curso por dentro da edição e regravava o histórico inteiro, o que apagaria os fatos do ciclo do semestre (parte B). A edição passa para as folhas do `/app`, e a rota vira `/app/new`.
12. **Id na URL do `/app`, não do passo a passo (14/12):** no passo a passo o id fica guardado na aba; no `/app` ele diz qual curso está aberto, e ir na URL permite recarregar, voltar e abrir por link no mesmo curso.
13. **Rascunho na API (14/12):** o navegador gerava o id e o `PUT` criava o plano se ele não existisse, ou seja, quem decidia que a entidade nascia era o navegador. Agora a API cria o rascunho e todos os ids desde a escolha do curso, mesmo sem conta, e isso também dá números de quem começa e de quem salva. O estado fica no vínculo, porque o rascunho tem curso e histórico.
14. **Tarefas manuais (14/12):** limpeza e manutenção rodam por botão no admin, não por rotina agendada, porque a hospedagem pode não ter tarefa em segundo plano.
15. **Prazo e limite do rascunho:** 30 dias parado para a limpeza; 20 rascunhos por hora por navegador. O limite por navegador é fraco (basta apagar o cookie), mas evita o abuso por engano sem guardar IP.
16. **Excluir arquiva por 30 dias (15/12):** quem exclui por engano, ou se arrepende, ainda tem como voltar. Resgatar é entrar de novo, sem e-mail nem token. Apagar de vez é tarefa manual do admin, como a dos rascunhos (decisão 14); o risco é a conta passar dos 30 dias se ninguém rodar a tarefa, e a política de privacidade precisa dizer o prazo.
