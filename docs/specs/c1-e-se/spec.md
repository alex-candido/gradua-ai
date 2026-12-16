# Spec C1: E se? (cenários) e arrastar as cadeiras

Status: **aprovada** (15/12; seção 6 revista e aprovada em 16/12: pré-requisito no arrastar). Parte C dividida (decisão do usuário, 15/12): C1 = cenários e arrastar; C2 = mudança de estrutura ou de curso (fluxo 5).

## 1. Objetivo

O aluno testa outro caminho sem estragar o plano principal (fluxo 4): cria um cenário a partir do plano, mexe nele, vê a formatura ao lado da do principal e decide entre descartar ou adotar. E, no plano ou no cenário, move uma cadeira de semestre arrastando o cartão, como no Asana e no Stellic.

## 2. Escopo

**Entra:** criar cenário (cópia do plano aberto), dar nome, mexer nele com as mesmas ações do plano (trilha, carga, limite de cadeiras, fixar, adiar, tirar), comparar com o principal, descartar, adotar como principal; arrastar a cadeira para outro semestre no computador e "Mover para…" no menu da cadeira (celular e teclado), no plano e no cenário.

**Fica para depois:** mudança de estrutura ou de curso (C2); comparar dois cenários entre si; compartilhar um cenário (parte D); arrastar na grade da semana.

## 3. Banco

Nada novo. A tabela `plans` já tem `kind` (`0` principal, `1` cenário), `name` e `source_plan_id`, com um principal por vínculo (índice único parcial); `plan_adjustments` guarda os ajustes de cada plano. `target_curriculum_id` fica nulo na C1.

## 4. O cenário

- **Criar:** copia do plano aberto (o principal ou outro cenário) a trilha, a carga, o limite de cadeiras, a meta de formatura e os ajustes. Nome padrão "Cenário N"; o aluno pode trocar (até 100 caracteres).
- **O que não é copiado:** o histórico, o ciclo do semestre e a semana pertencem ao vínculo, não ao plano. O cenário sempre parte do mesmo histórico do principal, e muda junto quando o histórico muda (o plano é calculado, não guardado).
- **No cenário só se mexe no futuro:** confirmar matrícula, registrar resultados, editar o histórico e a semana só no principal. Pelo id de um cenário, essas rotas respondem 400 `plan.scenario.cycle`.
- **Limite:** 5 cenários por vínculo (400 `plan.scenario.limit`).
- **Descartar:** apaga o cenário e os ajustes dele. O principal não pode ser apagado por aqui (400 `plan.scenario.main`).
- **Adotar:** numa transação, o principal vira cenário com o nome "Plano anterior (dd/mm)" e o cenário vira o principal (perde o `source_plan_id`). Como `/app/<id>` usa o id do plano, depois de adotar a tela vai para o id do novo principal.

## 5. Comparar

No modo cenário, a faixa "E se? · <nome>" no topo mostra a formatura do cenário ao lado da do principal ("Formatura 2031.1 · no plano principal 2030.2 · 1 semestre a mais"), com "Renomear", "Descartar" e "Adotar como principal". Na linha do tempo, as cadeiras que estão em outro semestre que no principal ganham a marca "mudou" (de 2027.1 para 2027.2). A comparação é feita no navegador, com o plano principal carregado ao lado.

## 6. Arrastar

- **Computador:** arrastar o cartão de uma cadeira planejada e soltar em outra coluna de semestre futuro = o ajuste "fixar neste semestre" (`PUT …/adjustments/{code}` com `pin`). A coluna de destino se destaca enquanto o cartão passa por cima; soltar no mesmo semestre não faz nada.
- **Celular e teclado:** "Mover para…" no menu da cadeira lista os semestres futuros do plano.
- **Não arrastam:** cadeiras já feitas, as do semestre em curso e as atividades (horas ao longo do curso). Também não são destinos o semestre em curso e os já passados.
- **Pré-requisito (decisão do usuário, 16/12):** um semestre em que um pré-requisito da cadeira ainda não vem antes (feito, em curso ou planejado num semestre anterior) não aceita soltar: durante o arrasto ele fica esmaecido com "Falta <cadeira> antes", e no "Mover para…" aparece desabilitado com o mesmo motivo. A folha da cadeira continua podendo fixar sem o pré-requisito, como já fazia.
- **Não coube:** o plano se recalcula ao soltar. Se o ajuste volta com `applied = false` (carga ou limite de cadeiras), o app desfaz o ajuste, a cadeira volta ao lugar e aparece o aviso "Não deu para pôr <cadeira> em 2027.2: <motivo>". Se o ajuste é aplicado e empurra outras cadeiras, o aviso lista o que mudou de semestre e oferece "Desfazer".
- **Sem biblioteca nova:** o arrasto do HTML (draggable, dragover, drop) no computador; o menu cobre celular e teclado.

## 7. API

| Rota | Quem | O que faz |
|---|---|---|
| `GET /api/v1/me/plans/{id}/scenarios` | aluno | cenários do vínculo do plano: id, nome, formatura, criado em |
| `POST /api/v1/me/plans/{id}/scenarios` | aluno | cria um cenário copiando o plano `{id}`; corpo opcional `{"name": "…"}`; devolve o detalhe do cenário |
| `PATCH /api/v1/me/plans/{id}` | aluno | ganha `name` (só em cenário) |
| `DELETE /api/v1/me/plans/{id}` | aluno | descarta um cenário |
| `POST /api/v1/me/plans/{id}/adopt` | aluno | o cenário vira o principal; devolve o detalhe dele |
| `GET /api/v1/me/plans/{id}` | aluno | ganha `kind` (`main` ou `scenario`), `name` e `mainId` (o id do principal do vínculo) |

`GET /api/v1/me/plans` (a troca de curso) continua listando só os principais. Plano de outro aluno: 404. Os ajustes (`PUT`/`DELETE …/adjustments/{code}`) e as preferências valem igual para principal e cenário.

## 8. Telas

- **Meu curso:** o botão "E se?" no topo abre um menu com os cenários (nome e formatura) e "Novo cenário". Em `/app/<id do cenário>`, a mesma tela em modo cenário: a faixa do item 5, sem pendência do ciclo nem botões de matrícula e resultados, e sem a aba "Minha semana" (ela leva à do principal).
- **Arrastar:** cartões das cadeiras da linha do tempo com alça de arrasto no computador; "Mover para…" no menu da cadeira.
- Segue o `06-processo-de-tela` (referências antes, peças no `/ui`, conferência no Chrome e no celular). Referência de produto: Stellic (cenários e arrastar entre semestres); de visual, a definir no passo das referências.

## 9. Critérios de aceite

- A aluna cria "E se eu trancar 2027.1", adia uma cadeira, vê a formatura do cenário ao lado da do principal e descarta: o principal fica igual.
- Ela cria outro cenário, adota, e o antigo principal aparece como "Plano anterior (dd/mm)" na lista de cenários.
- No principal, arrastar uma cadeira para o semestre seguinte a fixa lá e o plano se recalcula; arrastar para um semestre antes do pré-requisito não muda nada e avisa o motivo.
- No celular, "Mover para…" faz o mesmo que arrastar.
- No cenário não aparecem matrícula, resultados nem semana; as rotas do ciclo pelo id do cenário respondem 400.

## 10. Testes

- **API (Testcontainers):** criar cenário copia preferências e ajustes; limite de 5; mexer no cenário não muda o principal; descartar; não apagar o principal; adotar troca os papéis (e o índice de um principal por vínculo continua valendo); rotas do ciclo no cenário 400; plano de outro aluno 404; `kind`, `name` e `mainId` no detalhe.
- **Front (unidade, `bun test`):** o que mudou de semestre entre o cenário e o principal; quais semestres aceitam soltar uma cadeira.

## 11. Decisões para conferir

1. Limite de 5 cenários por vínculo.
2. Ao adotar, o antigo principal vira cenário "Plano anterior (dd/mm)" em vez de ser apagado.
3. Arrastar = "fixar neste semestre"; se não coube, desfaz e avisa (não guarda um ajuste que não vale).
4. Arrasto nativo do HTML, sem biblioteca; celular pelo menu "Mover para…".
5. Cenário em `/app/<id do cenário>`, na mesma tela de Meu curso.
