# Spec C2: mudar de curso (e de instituição)

Status: **aprovada** (16/12). Base: [01-produto](../../01-produto.md) (fluxo 5), [02-modelo-conceitual](../../02-modelo-conceitual.md), [C1](../c1-e-se/spec.md) (cenários).

Decisões do usuário (16/12): a mudança pode ser para **qualquer curso, de qualquer instituição**; o aproveitamento é **automático + sugerido + à mão**; ao adotar, **o aluno escolhe o semestre de ingresso** no curso novo.

## 1. Objetivo

O aluno pensa em trocar de curso (no mesmo campus, em outro campus ou em outra universidade) e quer saber, antes de decidir: o que do que já fez é aproveitado, o que falta e quando se forma. O Gradua Aí monta um cenário no curso novo, mostra o aproveitamento e a formatura lado a lado com o plano de hoje, e, se o aluno adotar, passa a planejar o curso novo, guardando o antigo como encerrado.

## 2. Escopo

- **Entra:** cenário de mudança (curso, estrutura e instituição de destino); aproveitamento automático, sugestões e marcação à mão; comparar com o plano de hoje; adotar (vínculo novo ligado ao antigo, ingresso escolhido); a mudança de estrutura do mesmo curso, que é o mesmo fluxo com outro destino (aparece quando o curso tiver mais de uma estrutura no catálogo).
- **Fica de fora:** duas graduações ao mesmo tempo (o produto mantém um curso ativo por conta); reabrir o curso encerrado; pedir ou acompanhar o aproveitamento na universidade (o app registra o que o aluno conta, não o processo oficial); importar histórico em PDF.

## 3. Banco

- `plans.target_curriculum_id` (já existe): no cenário de mudança, a estrutura de destino.
- **Nova tabela `plan_credits`:** o que o aluno decidiu sobre o aproveitamento num cenário de mudança.

| Coluna | Tipo | Regra |
|---|---|---|
| `plan_id` | BIGINT | FK `plans`, ON DELETE CASCADE, NOT NULL |
| `component_id` | BIGINT | FK `curricular_components`, NOT NULL; a cadeira **do curso novo** |
| `from_code` | VARCHAR(20) | nulo = marcada à mão sem dizer de onde; senão, o código da cadeira feita no curso antigo |
| `status` | SMALLINT | NOT NULL, CHECK 0–1: 0 aproveitada, 1 recusada (sugestão que o aluno disse que não vale) |
| `created_at` | TIMESTAMPTZ | NOT NULL |

PK (`plan_id`, `component_id`). Só cenário com `target_curriculum_id` tem linhas aqui.

- **`attempts.source`** ganha o valor 4, "mudança de curso" (migration que troca o CHECK e o `COMMENT ON COLUMN`).

## 4. O cenário de mudança

- **Criar:** pelo "E se?", "Mudar de curso…". O aluno escolhe instituição, campus, curso e estrutura (a mesma escolha do passo "Seu curso" do `/app/new`). Nasce um cenário do vínculo atual com `target_curriculum_id`, nome padrão "E se eu mudar para <curso> (<sigla>)". Não copia trilha nem ajustes (são do curso antigo); carga e limite de cadeiras ficam no padrão do curso novo. Conta no limite de 5 cenários.
- **Destino inválido:** a própria estrutura do vínculo (400 `plan.change.same`) ou estrutura inexistente (404).
- **O plano do cenário:** o planejador roda na estrutura de destino, com "já feitas" = as aproveitadas (seção 5) e sem cadeiras em curso. O semestre de partida é o mesmo do principal.
- **Ajustes e preferências** valem no cenário de mudança como em qualquer cenário (trilha, carga e ajustes do curso novo).
- **Ciclo, histórico e semana:** como na C1, não se mexe pelo cenário (400 `plan.scenario.cycle`).

## 5. Aproveitamento

Para cada cadeira do curso novo, em ordem:

1. **Automático:** o aluno já fez (aprovado ou aproveitado) uma cadeira com o **mesmo código** ou que cumpre uma **equivalência** do catálogo. Vale sobretudo na mesma instituição. Não precisa de confirmação.
2. **Sugerido:** uma cadeira feita no curso antigo com **nome parecido** (sem acento, maiúsculas, pontuação e com "I/II/1/2" iguais) e **carga igual ou maior**. Cada cadeira feita sugere no máximo uma do curso novo, e vice-versa. O aluno confirma (vira aproveitada) ou recusa (não sugere de novo).
3. **À mão:** o aluno marca qualquer outra cadeira do curso novo como aproveitada, dizendo de qual cadeira veio (opcional). Serve para o que a coordenação aprovou e o catálogo não sabe.

Atividades (horas complementares) não entram no aproveitamento nesta parte. As cadeiras feitas que não foram usadas aparecem como "Não aproveitadas".

## 6. Comparar

A faixa do cenário (C1) mostra a formatura do cenário e a do principal. No cenário de mudança, ela diz o destino ("E se eu mudar para Engenharia de Software · UFC Quixadá") e ganha o resumo do aproveitamento: "18 de 31 cadeiras aproveitadas · 1.120 h de 3.200 h". O resto da tela é o plano do curso novo, semestre a semestre.

## 7. Adotar

Confirmação com o semestre de ingresso no curso novo (vem preenchido com o próximo semestre; o aluno pode trocar, inclusive para o ingresso original). Numa transação:

1. cria o vínculo novo na estrutura de destino, com o ingresso escolhido e `previous_enrollment_id` = o vínculo de hoje;
2. grava os aproveitamentos (automáticos e confirmados) como tentativas `CREDITED`, `source` 4, num semestre concluído do vínculo novo: o último semestre concluído do vínculo antigo (onde o aluno estava ao mudar);
3. o cenário passa para o vínculo novo e vira o principal dele (sem `source_plan_id` e `target_curriculum_id`); as linhas de `plan_credits` são apagadas;
4. o vínculo antigo fica encerrado, com o histórico, o plano principal e os cenários dele guardados (somem da troca de curso, como já acontece ao encerrar um curso).

Depois de adotar, a tela vai para o id do novo principal. Desfazer a mudança fica de fora (seção 2).

## 8. API

| Rota | O que faz |
|---|---|
| `POST /api/v1/me/plans/{id}/scenarios` | ganha o corpo opcional `{"course": "<slug>", "curriculum": "<código>"}`: cria o cenário de mudança |
| `GET /api/v1/me/plans/{id}` | no cenário de mudança, ganha `target` (instituição, campus, curso, estrutura) e `credits` (resumo: cadeiras e horas aproveitadas) |
| `GET /api/v1/me/plans/{id}/credits` | as quatro listas: automáticas (cadeira nova + de onde veio), sugestões, marcadas à mão, não aproveitadas do curso antigo |
| `PUT /api/v1/me/plans/{id}/credits/{code}` | `{"status": "credited" \| "rejected", "from": "<código>" \| null}`; refaz o plano |
| `DELETE /api/v1/me/plans/{id}/credits/{code}` | desfaz a decisão (volta a ser sugestão ou nada) |
| `POST /api/v1/me/plans/{id}/adopt` | no cenário de mudança, exige `{"entry": "AAAA.P"}` (400 `plan.change.entry` sem ele ou fora do formato) |

`…/credits` em plano que não é cenário de mudança: 400 `plan.change.only`. Cadeira que não é do curso novo: 400 `plan.change.component`. Plano de outro aluno: 404.

## 9. Telas

Seguem o [06-processo-de-tela](../../06-processo-de-tela.md) (referências escolhidas antes, peças no `/ui`, Chrome e celular).

- **"Mudar de curso…"** no menu do "E se?": folha com a escolha de instituição, campus, curso e estrutura (as peças do `/app/new`), e "Simular mudança".
- **Faixa do cenário de mudança:** destino, resumo do aproveitamento, "Ver aproveitamento", Renomear, Descartar, "Adotar esta mudança".
- **Folha "Aproveitamento":** sugestões no topo (par "feita → nova", com Confirmar e Recusar), depois aproveitadas (automáticas e à mão, com desfazer nas à mão), não aproveitadas, e "Marcar outra cadeira" (busca nas cadeiras do curso novo).
- **Adotar:** diálogo com o semestre de ingresso, o que acontece com o curso de hoje (fica encerrado, com o histórico guardado) e "Adotar a mudança".

## 10. Critérios de aceite

- Criar um cenário de mudança para um curso de outra instituição e ver o plano do curso novo com o aproveitamento.
- Mesma instituição: cadeiras com o mesmo código ou equivalência aparecem aproveitadas sem o aluno fazer nada.
- Sugestão confirmada sai do plano (vira feita); recusada não volta; marcada à mão idem; desfazer devolve.
- Adotar com o ingresso escolhido: o curso novo vira o aberto, com os aproveitamentos no "Seu histórico"; o antigo some da troca de curso e continua guardado.
- O principal e os outros cenários do curso de hoje não mudam enquanto o aluno simula.

## 11. Testes

- Backend (MockMvc + Testcontainers): criar cenário de mudança (destino igual 400, inexistente 404, limite 5); aproveitamento automático por código e por equivalência; sugestão por nome e carga (carga menor não sugere; uma para uma); confirmar, recusar, à mão, desfazer; `…/credits` em principal 400; adotar sem `entry` 400; adotar cria o vínculo novo com `previous_enrollment_id`, as tentativas `CREDITED` e o principal novo, e encerra o antigo.
- Front (`bun test`): a normalização do nome para a sugestão, se ficar no front; senão, só backend.

## 12. Decisões para conferir

- O semestre onde os aproveitamentos ficam no histórico do curso novo: o último concluído do curso antigo (proposta da seção 7).
- A regra de "nome parecido" (seção 5): igualdade depois de normalizar, sem distância de edição. Mais simples e previsível; pode deixar de sugerir pares com nomes bem diferentes, que o aluno marca à mão.
