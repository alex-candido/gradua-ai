# Gradua Aí: processo para construir uma tela

Data: 11/12/2026. Status: em revisão.
Base: [05-ui-mapa.md](05-ui-mapa.md) (método, peças, fontes de referência e o plano de cada página).

Este é o passo a passo para toda página ou modal que ainda falta: `/app/week`, `/institutions/:slug`, `/institutions/:slug/courses/:course`, os modais de conta, o admin, `/s/:code`, `/u/:username` e as páginas de conteúdo. Ele saiu do que deu certo (e do que deu errado) no `/app/start` e no `/app`. Nenhum passo é pulado; cada um termina com algo que o usuário vê.

## Resumo

| # | Passo | Termina com |
|---|---|---|
| 0 | Preparar | ambiente no ar e a seção da página lida no `05-ui-mapa` |
| 1 | Pesquisar referências | 2–3 candidatos com captura e link, mostrados ao usuário |
| 2 | Escolher | escolha explícita do usuário, registrada no `05-ui-mapa` |
| 3 | Peças | peças novas ou alteradas no `/ui`, com todos os estados |
| 4 | Lógica e dados | composable ou store com a API real |
| 5 | Tela | página montada só com peças |
| 6 | Conferir | typecheck, teste automático e revisão de cada captura |
| 7 | Mostrar | relato do que mudou, com capturas e o que não foi verificado |
| 8 | Ajustar | rodada de correções até o usuário aprovar |
| 9 | Commit e push | commit com aprovação; push só quando pedido |

## 0. Preparar

1. Ler, nesta ordem: a seção da página no [05-ui-mapa.md](05-ui-mapa.md) (objetivo, ação principal, seções, estados, celular × computador), o trecho do [01-produto.md](01-produto.md) sobre ela e o que a API oferece (`frontend/app/types/api.d.ts` e os controllers).
2. Ver no `/ui` quais peças já existem. Tela nova começa pelas peças que já existem, não por peças novas.
3. Subir o ambiente local (sem ler nem escrever o `.env`):
   ```sh
   grep -v '^\s*#' .env.example | grep -v '^\s*$' > <pasta temporária>/env
   docker compose --env-file <pasta temporária>/env up -d --build
   ```
   A API leva uns 10 s para responder. Depois de cada mudança no frontend: `docker compose --env-file <env> up -d --build web`.
4. Se a página exige conta, usar a conta de teste local (abaixo).

## 1. Pesquisar referências

Regra do usuário: **nenhuma tela parte do zero**; toda tela parte de referências de qualidade mostradas antes.

1. Procurar nas fontes da tabela "Fontes de referência" do `05-ui-mapa` (blocks, componentes, bibliotecas de animação, produtos) e no registro do shadcn-vue (MCP `shadcnVue`).
2. Abrir cada candidato no Chrome pela extensão e **capturar a tela**. Descartar o que não serve como referência:
   - casca vazia (só a moldura, sem conteúdo);
   - página que não abre (acesso negado, exige login);
   - bloco com menu lateral, quando a página é sem menu lateral.
3. Mostrar ao usuário **2–3 candidatos**, cada um com:
   - captura e link;
   - o que se aproveita dele (por exemplo, "só a linha de números");
   - licença: **pago = só referência visual, nenhum código copiado**; gratuito = pode adaptar, com a licença conferida.
4. Dizer também o que foi olhado e descartado, e por quê.
5. Terminar com **uma recomendação** (pode ser uma combinação de candidatos) e uma pergunta direta: qual fica.

## 2. Escolher

1. Esperar a escolha explícita ("sim", "pode seguir", "a C"). "Ótimo" ou "perfeito" sozinho não é escolha.
2. Registrar na seção da página, no `05-ui-mapa`, a linha "**Referências escolhidas:**" com os links e o que vem de cada um.
3. Quando a dúvida for de forma (dois jeitos de mostrar a mesma coisa), montar uma **página temporária de comparação** (`pages/preview/<nome>.vue`) com as versões lado a lado, clicáveis, abrir no Chrome e mostrar. Apagar a página logo depois da escolha.

## 3. Peças

1. O que aparece em mais de uma tela, ou tem estados próprios, vira peça de domínio em `components/domain/` (nome sem prefixo).
2. **A peça existe no `/ui` antes de ir para uma tela**, com todos os estados e variações.
3. Variação nova entra **na peça**, como propriedade ou slot, nunca como CSS solto na tela.
4. Padrões fixos, iguais em todas as telas:
   - semestres: sempre a `TermTimeline` com `TermColumn` (não existe outra lista ou carrossel de semestres);
   - cadeira: sempre o `ComponentChip`, num formato só;
   - números do curso: `CourseStat`; pendência: `TaskCard`; progresso: `ProgressRing`.
5. Escolha entre muitas opções (campus, estado, estrutura): `Select`. Poucas opções curtas e de um clique: botões ou pílulas.

## 4. Lógica e dados

1. Lógica em composables (`composables/use<Tela>.ts`); estado compartilhado entre telas em store Pinia (`stores/`). O template só liga.
2. Dados reais da API. A estrutura curricular vai pelo **código** (`2024.1`), não pelo slug.
3. Toda seção com dados tem os estados: carregando (`Skeleton` no formato final), vazio (texto + ação), erro (texto + tentar de novo), sem conta (quando se aplica).
4. Página que exige conta usa `middleware: 'account'`.
5. A mesma conta dá o mesmo número em todas as telas: usar as funções de `utils/` (`percent`, `semesterNumber`…), não refazer a conta na tela.

**Armadilhas conhecidas de Pug e Tailwind** (já quebraram o build):
- dentro de `#[tag ...]` não pode haver `]` na expressão: usar uma função ou um computed;
- regex dentro de atributo é engolida: levar para o composable;
- aspas escapadas `\"` em atributo quebram: usar “ ”;
- `strong  {{ }}` perde o espaço: usar `#[strong {{ }}]` no meio do texto;
- classe com `:` (como `max-sm:hidden`) não vai no atalho `.classe` do Pug: usar uma classe própria no `<style>`;
- `@apply group` não funciona no Tailwind v4: `group` vai no atributo `class`;
- `v-else` precisa vir logo depois do `v-if` correspondente.

## 5. Tela

1. A página só compõe peças e seções; sem estilo repetido de outra tela.
2. Celular primeiro; no computador a tela ganha largura, não outra estrutura. A mesma largura de cartão em todos os passos de um fluxo.
3. Uma ação principal por tela.

## 6. Conferir

Nada é mostrado ao usuário sem passar por todos os itens:

1. `bunx nuxi typecheck` com **0 erros**.
2. Rebuild do `web` sem erro de build.
3. **Teste automático** (Playwright, na pasta temporária, com o Chrome do sistema) do caminho principal, no computador (1280×860) e no celular (390×844): sem erro no console, exceto o 401 esperado do `/me` sem login.
4. **Percorrer no Chrome pela extensão** cada passo e cada estado (vazio, carregando, erro, sem conta).
5. **Revisar cada captura**, no computador e no celular, com esta lista:
   - largura igual entre passos e telas do mesmo fluxo;
   - alinhamento (ícones, selos e textos no topo ou no centro, de forma coerente);
   - texto quebrando palavra por palavra ou linha órfã;
   - informação repetida (o mesmo dado em dois lugares do mesmo cartão);
   - sobra de espaço ou elemento sozinho numa linha;
   - nada cortado ou vazando para o lado no celular (abas, filtros, botões);
   - números iguais entre telas (o mesmo % no resultado e no `/app`);
   - rótulos que digam o que é ("agora" só no semestre atual de verdade);
   - estados visíveis no celular (trechos vazios da barra de passos, desativados);
   - controles nativos destoando (setas do campo de número, selects do navegador).
6. Corrigir o que achar e conferir de novo.

## 7. Mostrar

1. Relatar ao usuário, em português simples: o que mudou, com capturas (computador e celular), e **o que não foi verificado**.
2. Problemas achados e corrigidos no caminho entram no relato.
3. Terminar com uma pergunta só: a aprovação do próximo passo (normalmente, o commit).

## 8. Ajustar

1. Cada pedido do usuário vira uma correção; quando o pedido for ambíguo (qual passo, qual parte), dizer como entendeu e pedir confirmação no fim do relato.
2. Repetir os passos 6 e 7 a cada rodada.

## 9. Commit e push

1. Commit **só com aprovação** ("sim", "pode commitar", "prossiga"), em português: `tipo(escopo): descrição`, terminando com a linha `Co-Authored-By` combinada.
2. Documentos em commit próprio (`docs: …`).
3. Push **só quando pedido**. O `main` publica em produção. Push que reescreve o remoto (`--force`) só com confirmação explícita naquele momento.

## Conta de teste local

- Credenciais no arquivo `test-account.local.txt`, na raiz do projeto, fora do git (está em `.git/info/exclude`). **Nunca no chat.**
- Para testes automáticos, criar uma conta descartável a cada rodada (e-mail `@example.test` e senha aleatória), sem guardar.
- Ajustes só no banco local (por exemplo, marcar o e-mail como confirmado), nunca em produção.

## Pronto quando

- [ ] referências mostradas e escolha registrada no `05-ui-mapa`;
- [ ] peças novas ou alteradas no `/ui`;
- [ ] estados carregando, vazio, erro e sem conta;
- [ ] typecheck 0 erros, build ok, teste automático ok no computador e no celular;
- [ ] capturas revisadas com a lista do passo 6;
- [ ] relato mostrado, com o que não foi verificado;
- [ ] aprovação do usuário e commit.
