# Gradua Aí: mapa de seções e componentes

Data: 09/12/2026. Status: em revisão (14/12/2026: passo a passo só cria, rota `/app/new`, edição nas folhas do `/app`).
Base: [04-ui-ux.md](04-ui-ux.md) (áreas, telas, shadcn-vue).

## 1. Método

Nada de tela desenhada solta. Cada tela é montada de peças definidas antes, em quatro camadas:

| Camada | O que é | Onde fica |
|---|---|---|
| **1. Base** | componentes do shadcn-vue com as nossas cores | `components/ui/` (HTML) |
| **2. Domínio** | peças do Gradua Aí, reaproveitadas em várias telas | `components/<área>/` (Pug) |
| **3. Seções** | blocos de página com um objetivo só | `components/<área>/sections/` |
| **4. Páginas** | composição de seções | `pages/` |

**Regras:**
- Uma **ação principal** por tela; as outras ficam visualmente abaixo dela.
- Componente de domínio só existe se aparece em **duas ou mais telas**, ou se tem estados próprios que valem isolar.
- Toda seção com dados tem os estados: **carregando** (skeleton com o formato final), **vazio** (texto + ação), **erro** (texto + tentar de novo).
- A **mesma coisa tem a mesma cara** em todo lugar: a cadeira, o semestre e o progresso não mudam de forma de uma tela para outra.
- **Celular primeiro**; no computador a tela ganha largura, não outra estrutura.
- Lógica nos composables; o template só liga (padrão já combinado).

**Curadoria de blocks (decisão do usuário, 09/12):** cada seção parte de um block de referência de qualidade, não do zero. Para cada seção, 2–3 candidatos lado a lado com link (shadcn-vue blocks, shadcn/ui blocks, bibliotecas da comunidade: [shadcn-ui-blocks.com](https://www.shadcn-ui-blocks.com/), [shadcnstudio.com/blocks](https://shadcnstudio.com/blocks), [shadcnuikit.com/blocks](https://shadcnuikit.com/blocks), shadcnblocks (tem versão em Vue), Tailark (landing), Aceternity UI (animações de landing), ReUI e Shadcn Space (app e painel, calendário), Origin UI Vue, Inspira UI e UI Thing (já em Vue/Nuxt), shadcn.io e outras); o usuário escolhe; o escolhido fica registrado na seção; a adaptação recebe as nossas cores, os componentes de domínio e os estados que os blocks não trazem, e é comparada com o original no `/ui`. Blocks em React são traduzidos para Vue (mesmos componentes); a licença de cada um é conferida antes de copiar — sem licença para copiar, o block vira só referência visual.

**Fontes de referência** (todas entram na curadoria; licença conferida antes de copiar código):

| Tipo | Biblioteca | Para quê | Observação |
|---|---|---|---|
| Blocks | [shadcn-vue blocks](https://www.shadcn-vue.com/blocks) | app e admin (sidebar, login, painel, calendário) | Vue, grátis; acessível pelo MCP `shadcnVue` |
| Blocks | [shadcn-ui-blocks.com](https://www.shadcn-ui-blocks.com/) | landing (features, stats, CTA, footers) | grátis; React |
| Blocks | [shadcnblocks](https://www.shadcnblocks.com/blocks) / [Vue](https://www.shadcnblocksvue.com) | landing e app; footer, navbar | grátis e pagos |
| Blocks | [shadcnuikit](https://shadcnuikit.com/blocks) | herói, how it works, navbars | maioria paga (só referência visual) |
| Blocks | [shadcnstudio](https://shadcnstudio.com/blocks) | bento, kanban, estatísticas | grátis e pagos |
| Blocks | [Tailark](https://tailark.com/) | landing | |
| Blocks | [ReUI](https://reui.io/) e Shadcn Space | app, painel, filtros, calendário | ReUI pago |
| Blocks | [shadcn.io](https://www.shadcn.io/) | catálogo grande, MCP pago | independente do shadcn |
| Componentes | [Kibo UI](https://www.kibo-ui.com/) | status, pill, kanban | aberto; React |
| Componentes | [Dice UI](https://www.diceui.com/) | kanban, circular progress, stat | aberto; React |
| Componentes Vue | Origin UI Vue, [Inspira UI](https://inspira-ui.com/), UI Thing | portes em Vue/Nuxt | Inspira = Magic UI/Aceternity em Vue |
| Animação | [Magic UI](https://magicui.design/docs/components) | number ticker, progresso circular, confete, animated beam, blur fade | React + motion |
| Animação | [Aceternity UI](https://ui.aceternity.com/) | efeitos de landing | React |
| Animação | [Animata](https://animata.design/components) | timeline animada, progress, counter | React |
| Animação | [Cult UI](https://www.cult-ui.com/docs/components) | onboarding, wizard expandable, dynamic island, toast | React + motion |
| Animação | [Eldora UI](https://www.eldoraui.site/docs/components) | título palavra por palavra, badge animado, botão brilhante | React |
| Animação | [Lukacho UI](https://ui.lukacho.com/components) | fundo do herói (grid beam), skeleton, marquee | React |
| Tema | [tweakcn](https://tweakcn.com/) | editar o tema; colar o `:root` em `theme.css` | |
| Produtos | Stellic, Coursicle, Degree Works, MyPlan | fluxos de planejamento acadêmico | só referência de produto |

Componentes de animação em React são refeitos com a animação do Vue e do Tailwind, sem acrescentar `motion`.

**Para cada página:** objetivo (uma frase), ação principal, seções em ordem, componentes de cada seção, estados, diferença celular × computador.

## 2. Inventário do que existe

| Hoje | Destino |
|---|---|
| `site/Header`, `site/Footer`, `site/Logo`, `site/Container` | refazer como layout da landing (`LandingHeader`, `LandingFooter`); `Logo` fica |
| `site/UpdateBar`, `site/Breadcrumb`, `site/SectionPage`, `site/Section`, `site/Team` | ficam nas páginas de conteúdo, refeitos com a base |
| `home/Hero`, `home/HowItWorks`, `home/CourseFinder` | viram seções da nova `/` (herói, tutorial, busca) |
| `home/InstitutionCard`, `InstitutionResults`, `InstitutionSearch` | viram `InstitutionCard` + seção `InstitutionGrid` |
| `institutions/CourseCard`, `CourseResults`, `CourseSearch`, `Header` | viram `CourseCard` + seções da página da universidade |
| `curricula/TermSection`, `TermShortcut`, `ProgressPanel`, `CourseFacts`, `ActivitySection`, `MobileBar` | a ideia vai para o app (`TermColumn`, atalho "estou no Nº semestre", `ProgressRing`); a página do curso fica só de leitura |
| `curricula/PrerequisiteMap` | fica (página do curso e folha da cadeira), refeito |
| `plan/*` (`Summary`, `Tabs`, `TermCard`, `Options`, `Adjustments`, `WhatIf`, `Actions`, `Completed`) | saem com o `/planner`; as ideias viram peças do app (linha do tempo, folha da cadeira, modo simulação) |
| `common/ProgressLine`, `common/Steps` | substituídos por `Progress` e `Stepper` da base |
| `auth/Modal`, `auth/EmailBanner`, `settings/Modal` | refeitos com `Dialog`, `Tabs`, `Form`, `Alert` da base |
| páginas do admin | refeitas com `Sidebar`, `DataTable`, `Card` da base |

## 3. Catálogo

### Camada 1: base (shadcn-vue)

`Button`, `Input`, `Label`, `Form`, `Select`, `Combobox`, `Checkbox`, `Switch`, `Dialog`, `Sheet` (folha por baixo/ao lado), `Drawer`, `Tabs`, `Card`, `Badge`, `Avatar`, `DropdownMenu`, `Tooltip`, `Popover`, `Progress`, `Skeleton`, `Alert`, `Sonner` (avisos rápidos), `Separator`, `ScrollArea`, `Carousel` (linha do tempo), `Table`/`DataTable`, `Sidebar` (admin), `Stepper` (criar o plano), `Command` (busca).

Cores: as variáveis do shadcn recebem a nossa paleta (`--primary` = petróleo, `--accent` = laranja, `--success` = verde, `--muted`, `--border`…). Fontes: Space Grotesk nos títulos, Inter no texto.

**Botão (13/12, referência [shadcn/studio](https://shadcnstudio.com/docs/components/button)):** principal com volume (brilho branco por dentro, contorno fino e sombra pequena), 40 px de altura, cantos de 10 px e mais espaço nas laterais; secundário e contorno com sombra leve. Variações novas: `highlight` (laranja com volume, ação de destaque) e as claras coloridas `success`, `warning` e `destructive` (fundo claro, texto na cor).

**Botões por caso (14/12, seção no `/ui`):** ação principal escura com seta que anda; ao lado dela, a clara (`secondary`); passo a passo com "Voltar" só texto e "Continuar" escuro; salvar com ícone à esquerda; "Tentar de novo" com contorno e ícone; "Ver mais" com contorno na largura toda e seta para baixo; filtro com contagem em bolinha; limpar e cancelar só texto; páginas de apoio como link com seta; só ícone redondo com contorno; ação que apaga em vermelho claro com lixeira.

### Camada 2: domínio

| Componente | Para que serve | Onde aparece | Variações / estados |
|---|---|---|---|
| `InstitutionCard` | uma universidade no catálogo | `/`, busca | com logo/sigla, nº de cursos, cidade; carregando |
| `CourseCard` | um curso | universidade, busca, criar o plano | grau, turno, campus; selecionado |
| `ComponentChip` | **a cadeira**, sempre igual | linha do tempo, folha, página do curso, semana, criar o plano | feita, em curso, planejada, disponível, bloqueada (pré-requisito), fixada, reprovada; linha extra opcional ("Exige: …"); **um formato só** |
| `TermColumn` | **um semestre** com suas cadeiras | linha do tempo, página do curso, compartilhado | passado (verde), atual ("agora"), futuro; carga e nº de cadeiras (ou "3 de 5 feitas"); acima do limite; ação no topo ("Marcar todas") |
| `TermTimeline` | **a linha do tempo de semestres**, a mesma em todas as telas | criar o plano (o que já cursou e o resultado), `/app`, compartilhado | rola para o lado com setas no computador e deslizando no celular; cada semestre é um `TermColumn` |
| `ProgressRing` | % concluído | topo do app, compartilhado, perfil | tamanho grande e pequeno; toque abre detalhes |
| `GraduationForecast` | formatura prevista | topo do app, modo simulação, compartilhado | normal; comparando ("2030.1 → 2030.2", melhor/pior) |
| `RequirementGroups` | quanto falta por grupo (obrigatórias, optativas, atividades) | detalhes do progresso, página do curso | barras por grupo |
| `TaskCard` | a pendência do momento | topo do app | confirmar matrícula, "Como foi?", e-mail não confirmado; com ação |
| `ComponentSheet` | ações e detalhes de uma cadeira | app, página do curso (só leitura) | ações (fixar, adiar, tirar), pré-requisitos, libera, resultado |
| `PrerequisiteMap` | o que exige e o que libera | página do curso, folha da cadeira | mapa inteiro; recorte de uma cadeira |
| `WeekGrid` | a grade de horários | Minha semana, compartilhado | semana, dias úteis; choque de horário; vazia |
| `SimulationBar` | aviso do modo "E se?" (feito como `AppScenarioBar`, C1) | app | nome do cenário, formatura dele e a do principal com a diferença; renomear, descartar, adotar |
| `TermShortcut` | "Estou no Nº semestre": marca as obrigatórias dos semestres anteriores | criar o plano, editar histórico | escolha do semestre; resumo do que foi marcado |
| `CurriculumPicker` | escolher a estrutura curricular de um curso | página do curso, criar o plano | atual marcada; antigas; fora do catálogo |
| `ScheduleInput` | o horário de uma cadeira | Minha semana | colar código do SIGAA (`24M12`) com prévia; ou dias e horas manuais; sala e professor opcionais; código inválido |

### Regra de padronização

- Semestres aparecem sempre pela `TermTimeline`; não existe outra lista ou carrossel de semestres.
- A cadeira (`ComponentChip`) tem um formato só em todas as telas.
- Antes de ser usada numa tela, a peça existe no `/ui`.
- Variação nova entra na peça, como propriedade, e não na tela.

## 4. Páginas

### `/` (primeira página)

- **Objetivo:** quem chega entende em segundos o que o Gradua Aí faz e acha a sua universidade.
- **Ação principal:** "Começar meu plano" (vai para `/app/new`).
- **Seções, em ordem:**

| # | Seção | Componentes | Notas |
|---|---|---|---|
| 1 | `LandingHero` | título, frase curta, busca em pílula com "Buscar" dentro (lista no formato `Command`, com grupos Universidades e Cursos, setas, Enter e Esc) e, embaixo, os botões "Começar meu plano" (principal com volume) e "Ver como funciona" (cinza claro), no estilo da home da shadcn/studio; celular ilustrado (`IllustrationHeroPhone`) | revisto em 14/12: a busca leva direto à universidade ou ao curso; sem resultado, sugere pedir a universidade; a lista abre por cima da página, sem corte |
| 2 | `InstitutionGrid` | `InstitutionCard` × N, filtro por estado | como no Coursicle; "Sua universidade não está aqui?" com pedido |
| 3 | `Tutorial` | 3 passos com o app de verdade em movimento: escolher o curso → marcar o que cursou → ver a formatura | peça de maior cuidado da landing; usa `ComponentChip`, `TermColumn`, `GraduationForecast` com dados de exemplo |
| 4 | `FeatureHighlights` | `Card` × 3–4: plano até a formatura, ciclo do semestre, minha semana, E se? | cada um com uma imagem real da tela |
| 5 | `TrustBand` | fonte dos dados, versão do catálogo, "gratuito e aberto" | liga para `/transparency/data` |
| 6 | `FinalCta` | `Button` "Começar meu plano" | repete a ação principal |

- **Estados:** catálogo carregando (`Skeleton` dos cartões); busca sem resultado (sugere pedir a universidade).
- **Celular × computador:** no celular, cartões em 2 colunas e tutorial em passos empilhados; no computador, 4 colunas e tutorial lado a lado.

### `/app` (Meu curso)

- **Referências escolhidas (11/12):** barra de cima com abas, sem menu lateral ([shadcnblocks Dashboard 10](https://www.shadcnblocks.com/block/dashboard10)); linha de números no topo ([shadcn/studio Dashboard Shell 10](https://shadcnstudio.com/blocks/dashboard-and-application/dashboard-shell)); semestres como quadro, com contagem no cabeçalho da coluna ([ReUI Kanban Board 3](https://reui.io/blocks/application/kanban-board/kanban-board-3)). Os três são pagos: só referência visual.
- **Feito (11/12):** `AppTopBar` (curso, abas Meu curso / Minha semana, conta), `CourseStat` × 4 (% feito, formatura, semestres que faltam, próximo semestre), `TaskCard` (e-mail não confirmado; cadeiras fora do plano; "Agora não" esconde), `TermTimeline` com "Já feitas" (4 visíveis, "Ver as outras") e os semestres do plano; `AppTabBar` no celular. O plano vem do rascunho do `/app/new` guardado no navegador (store `plan`); guardar o plano na conta depende de uma parte nova do backend.
- **Referências da T08 (14/12):** "Primeiros passos" como lista aberta com contagem, fechar e a ação de cada passo ao lado ([shadcnblocks Onboarding 3](https://www.shadcnblocks.com/block/onboarding3), pago: só visual); troca de curso no nome do curso, no padrão do seletor de times ([shadcn-vue sidebar-07](https://www.shadcn-vue.com/blocks/sidebar#sidebar-07), grátis), em menu no computador e folha por baixo no celular; folha "Preferências" ao lado no computador ([Sheet](https://www.shadcn-vue.com/docs/components/sheet)) e por baixo no celular, com as horas em número grande e − e + ([Drawer](https://www.shadcn-vue.com/docs/components/drawer)).
- **Feito na T08 (14/12):** `PanelSheet` (folha do painel, ao lado ou por baixo), `NumberStepper`, `FirstSteps` e `CourseSwitcher` no `/ui`; o `/app` lê os planos da conta, troca de curso (sempre visível, para dar acesso a "Adicionar outro curso" e "Encerrar este curso" mesmo com um curso só), encerra com confirmação, mostra "Primeiros passos" por plano e a folha "Preferências" (`PATCH`). Com "Primeiros passos" na tela, o aviso de e-mail sai do `TaskCard`.
- **Endereços (14/12):** `/app/<id do plano>` e `/app/<id do plano>/week`; `/app` redireciona para o último curso aberto. A troca de curso muda o endereço.
- **Folha da cadeira no `/app` (14/12):** a mesma `ComponentSheet` da página do curso (referência já escolhida, shadcn/studio Product Quick View 1), com a peça `AdjustmentForm` no topo: pílulas da ação (Fixar em…, Adiar para…, Tirar do plano, este só para optativa), um `Select` do semestre e "Salvar e refazer o plano"; "Desfazer ajuste" quando há ajuste. A cadeira ajustada leva um ícone no `ComponentChip`; as tiradas do plano ficam em "Fora do plano", abaixo da linha do tempo.
- **Configurações → Conta, dados e exclusão (14/12):** referências shadcn/studio Account Settings 13, 03 e 01 (pagas, só visual). Fim da aba Conta com duas linhas `SettingsActionRow` (título, frase e ação à direita; no celular a ação desce): "Baixar meus dados" e "Excluir conta", o vermelho só no botão. A confirmação é um `Dialog` pequeno (`SettingsDeleteAccountDialog`) com o campo da senha ou EXCLUIR, e "Excluir conta" só ativo com o campo preenchido. Desde 15/12 o texto explica que a conta sai do ar e é apagada de vez em 30 dias, e que basta entrar de novo para mantê-la.
- **Matrícula do semestre (B1, 14/12):** **Referência escolhida:** caixa de marcar em cartão do shadcn-vue ([Checkbox](https://www.shadcn-vue.com/docs/components/checkbox), grátis), no lugar dos chips do passo a passo (mostram menos de cada cadeira). `TaskCard` "Confirme sua matrícula de …" acima do plano; a ação abre a folha do painel "Matrícula de …" com a peça `EnrollmentList`: contagem e horas no topo, uma linha com borda por cadeira (nome, código, horas), as do plano já marcadas; "Adicionar cadeira" abre uma busca (nome ou código, sem acento) com até 6 resultados. Rodapé: "Confirmar matrícula" e, abaixo, "Não vou cursar este semestre". Datas aproximadas aparecem escritas assim no lembrete.
- **"Como foi?" do semestre (B1, 14/12):** **Referência escolhida:** grupo de botões do shadcn-vue ([Toggle Group](https://www.shadcn-vue.com/docs/components/toggle-group), grátis), no lugar de um `Select` por cadeira (dois toques). Peça `ResultList`: uma linha com borda por cadeira e, embaixo, Aprovado / Reprovado / Trancado lado a lado; atividade aprovada ganha "Horas cumpridas" (vazio = carga da cadeira). Salvar troca o conteúdo da folha pela peça `GraduationChange` ("A formatura passou de … para …" ou "continua em …") e "Ver o plano" (escolhido no lugar de um aviso que some sozinho). `TaskCard` "Como foi 2026.2?" a partir de 14 dias antes do fim. Na linha do tempo, os semestres do ciclo aparecem entre "Já feitas" e o plano (em curso, concluído ou trancado), com a ação no pé da coluna: "Corrigir matrícula", "Contar como foi" ou "Corrigir resultados"; cadeira trancada tem o estado "Trancada" no chip.
- **Conta arquivada (15/12):** **Referências escolhidas:** o aviso de aceite pendente da própria janela de entrar (escolhido) e o AlertDialog do shadcn-vue (descartado, para não ter dois jeitos de mostrar o mesmo tipo de decisão). Tela `restore` na janela de entrar (`AuthModal`): abre sozinha quando o `/me` traz `deletesAt`, não fecha por fora; título com os dias que faltam, frase com a data em que tudo é apagado, botão "Manter minha conta" e, embaixo, "Não quer manter? Sair da conta". Manter recarrega a página.
- **E se? (C1, 15/12):** referências: branches do Figma (cópia com nome, caminho "Arquivo › Branch" sempre à vista, comparar com o principal, "Merge"), o what-if do Stellic (prova de que o recurso é procurado) e a faixa fina do shadcnblocks Banner 1 (grátis). Forma A escolhida: botão "E se?" ao lado de Preferências com o menu dos cenários (formatura de cada um) e "Novo cenário"; no cenário, faixa escura abaixo da barra do topo ("E se? · nome", formatura do cenário e a do principal com a diferença; Renomear, Descartar, Adotar como principal), fundo da página tingido, caminho "Curso › Cenário" no topo e a marca "Mudou · no principal: 2027.1" nas cadeiras; sem "Seu histórico" e sem os botões do ciclo; as abas levam ao principal.
- **Arrastar (C1 T06, 16/12):** referências: Atlassian Pragmatic drag and drop (alça de pontinhos ao passar o mouse, cartão de origem apagado, "Mover para…" no menu do cartão), escolhido no lugar do ReUI Kanban (cartão inteiro arrastável com espaço reservado tracejado); aviso em toast (Sonner) no lugar de uma faixa fixa. Feito: `MovableChip` (alça e "⋮" só ao passar o mouse no computador, "⋮" sempre visível no celular), `TermColumn` com os estados aceita (borda tracejada), por cima ("Soltar em 2028.1 · fica com 224 h") e não aceita (esmaecida, com "Falta <cadeira> antes" quando é o pré-requisito); toast "<cadeira> foi para 2028.1" com o que mais mudou (até 3 e "mais N") e "Desfazer" por 8 s.
- **Edição (14/12):** sem "Ajustar respostas". Curso na troca de curso do topo; histórico na folha "Seu histórico" (a mesma lista do passo "O que já cursou"); preferências na folha "Preferências"; cadeira na `ComponentSheet`. Cada folha salva na conta e recalcula o plano.
- **Objetivo:** a aluna sabe onde está no curso e o que fazer agora.
- **Ação principal:** a do `TaskCard` (quando houver); sem pendência, tocar numa cadeira para ajustar.
- **Seções, em ordem:**

| # | Seção | Componentes | Notas |
|---|---|---|---|
| 1 | `AppTopBar` | `Logo`, nome do curso, `Avatar` com `DropdownMenu` (configurações, sair) | sem menu lateral |
| 2 | `CourseStatus` | `ProgressRing`, `GraduationForecast` | tocar abre `Sheet` com `RequirementGroups` |
| 3 | `TaskCard` | `Card` + `Button` | some quando não há pendência |
| 4 | `TermTimeline` | `Carousel` de `TermColumn` com `ComponentChip` | abre no semestre atual; passados em verde à esquerda |
| 5 | `PlanActions` | `Button` "E se?", `Button` "Compartilhar" | "E se?" liga `SimulationBar` e muda a cor da tela |
| — | `ComponentSheet` | `Sheet` | abre ao tocar numa cadeira |
| — | `AppTabBar` | Curso, Semana | só no celular, embaixo |

- **Estados:** sem plano → vai para `/app/new`; sem conta → rascunho no navegador, com aviso "Salve para não perder" e `Button` "Salvar"; carregando → `Skeleton` do anel e de três colunas.
- **Celular × computador:** no celular, a linha do tempo mostra 1,2 semestre (o próximo aparece cortado, convidando a deslizar) e a folha abre por baixo; no computador, 4–5 semestres e a folha abre ao lado.

### `/app/new` (criar o plano; antes `/app/start`)

- **Objetivo:** em poucos minutos, a aluna sai com um plano que é a cara da situação dela.
- **Ação principal:** "Continuar" em cada passo; no fim, "Ver meu plano".
- **Formato:** um passo por tela, com `Stepper` no topo (1 de 5…), "Voltar" sempre disponível. Cada passo cabe no celular sem rolar muito. Entrando por "Planejar este curso", os passos 1 e 2 já vêm preenchidos e o stepper começa no 3.

| Passo | Pergunta | Componentes | Notas |
|---|---|---|---|
| 1 | Qual a sua universidade? | busca + filtro por tipo (pílulas) e estado (`Select`) + cartões em grade | sem filtro, mostra as 6 mais buscadas; com filtro, 12 por vez e "ver mais" |
| 2 | Qual o seu curso? | busca + `Select` de campus, grau e turno + cartões agrupados por campus | o grupo mostra a quantidade de cursos; o nome do curso vem sem o campus |
| 3 | Qual a sua estrutura curricular? | `Select` com a estrutura em vigor já marcada | sempre aparece; abaixo, carga total e nº de semestres |
| 4 | Quando você entrou? | botões de período, do mais recente ao mais antigo, cada um com "Nº sem." | embaixo, uma linha: "Em 2026.2, você está no 6º semestre" |
| 5 | O que você já cursou? | abas Obrigatórias (atalho + `TermTimeline`), Optativas (busca + cadeiras), Atividades (horas feitas de cada uma) | a cadeira mostra o que exige (e o sugerido, marcado como não oficial); progresso na barra de baixo; aviso de cadeira sem pré-requisito |
| 6 | Como você quer cursar? | trilha (cartões, se o curso tiver), horas por semestre, cadeiras por semestre | horas mostram quanto dá por semana; cadeiras acima do que cabe nas horas ficam bloqueadas |
| — | Gerando seu plano | animação curta montando as colunas | não é espera falsa: é o cálculo de verdade |
| — | Seu plano está pronto (`/app/new/result`, variação A escolhida em 14/12) | `ProgressRing` + frase com %, semestres que faltam e formatura; barras por grupo pequenas; "Como o plano foi montado" em dois grupos, "Seu curso e histórico" (estrutura, ingresso, já feitas) e "Suas preferências" (trilha, carga, cadeiras); tocar volta ao passo; cartão "Seu próximo semestre" com as 3 primeiras cadeiras, "+N" e horas por semana; "Ver todos os semestres" abre uma folha por baixo com a `TermTimeline`; lista "Com o plano salvo" (ajustar cadeiras, registrar cada semestre, simular "E se?") | botão "Salvar meu plano" (com conta: "Abrir meu curso"), no tamanho normal também no celular → `/app`; sem conta, abre o cadastro; "Ajustar respostas" volta às cadeiras feitas |

- **Passos na URL (14/12):** cada passo tem endereço próprio: `/app/new/institution`, `/course`, `/curriculum`, `/entry`, `/completed`, `/preferences` e o resultado em `/app/new/result`. A URL guarda só o passo; as respostas ficam na sessão da aba (sobrevivem a recarregar e ao cadastro). Entrar em `/app/new` sem passo, ou por "Planejar este curso", sempre começa uma criação nova; depois de salvo, nada se edita por aqui: a edição fica nas folhas do `/app` (14/12). Não dá para pular passo: um endereço adiante do que já foi respondido volta para o primeiro passo que falta (substituindo a entrada do histórico, sem mensagem). "Continuar" empilha no histórico, então o Voltar do navegador e do celular volta um passo. Recarregar o resultado refaz o cálculo; sem respostas suficientes, volta ao passo que falta.
- **Passos que aparecem (14/12):** o passo da estrutura some quando o curso só tem uma; entrando por "Planejar este curso", universidade e curso somem da contagem (corrigir pelo trilho de respostas devolve os passos). O "Passo N de M" conta só os que aparecem.
- **Rascunho × plano salvo (14/12):** o rascunho da criação fica na sessão da aba e some ao fechar; "Salvar meu plano" copia as respostas para o plano salvo, que é o que o `/app` mostra (no navegador até a parte A3 guardar na conta).
- **Padrão dos passos (14/12):** pergunta + uma linha de ajuda; um só cartão de escolha (`StartChoiceCard`, com versão compacta para períodos e opções de carga); filtro único (`StartFilters`: pílulas do filtro principal + os outros filtros em selects na mesma linha no computador, e no botão "Filtros" com folha por baixo só no celular); a escolha feita fica sempre à vista; "O que já cursou" em lista de semestres que abre e fecha; no celular, "Continuar" largo e fixo embaixo.
- **Guia do primeiro uso:** na primeira abertura do `/app` depois daqui, três dicas curtas apontando a formatura, uma cadeira ("toque para ajustar") e o "E se?". Pode pular; não volta depois.
- **Estados:** catálogo carregando (`Skeleton` dos cartões); universidade sem o curso (pedido de inclusão); sem conta, o progresso dos passos fica no navegador e sobrevive a recarregar a página.
- **Celular × computador:** no celular, tela cheia com o botão "Continuar" fixo embaixo; no computador, cartão central da mesma largura em todos os passos; os semestres sempre na `TermTimeline`.

### `/app/week` (Minha semana)

- **Objetivo:** a aluna vê a semana de aulas do semestre atual e nunca é pega por choque de horário.
- **Ação principal:** sem horários ainda, "Adicionar horários"; com horários, só consultar.
- **Seções, em ordem:**

| # | Seção | Componentes | Notas |
|---|---|---|---|
| 1 | `AppTopBar` | o mesmo do `/app` | |
| 2 | `WeekHeader` | nome do semestre (2026.2), `Tabs` Semana / Dias úteis, `Button` "Exportar para a agenda" | exportar gera `.ics` com as aulas até o fim do semestre |
| 3 | `WeekGrid` | blocos por aula com a cor da cadeira (a mesma do `ComponentChip`), sala embaixo | choque de horário: os dois blocos lado a lado com borda de alerta e aviso no topo |
| 4 | `PendingSchedules` | lista das cadeiras do semestre ainda sem horário, cada uma com "Adicionar" | some quando todas têm horário |
| — | `ScheduleSheet` | `Sheet` com `ScheduleInput` | abre em "Adicionar" ou ao tocar num bloco (editar, remover) |
| — | `AppTabBar` | Curso, Semana | só no celular |

- **Colar do SIGAA:** a aluna cola `24M12`; a prévia mostra "segunda e quarta, 8h–10h" antes de salvar. Também aceita colar vários de uma vez (a lista do comprovante de matrícula), casando pelo código da cadeira.
- **Estados:** matrícula ainda não confirmada → `TaskCard` "Confirme sua matrícula de 2026.2" levando ao `/app`; sem nenhum horário → ilustração + "Adicionar horários" + "Colar do SIGAA"; fora do período letivo → mostra o próximo semestre planejado como prévia, sem horários.
- **Celular × computador:** no celular, um dia por vez deslizando de lado, com a semana numa faixa de dias no topo (hoje destacado); no computador, a semana inteira em colunas.

- **Referências escolhidas (15/12):** computador, a semana como grade com régua de horas e blocos com nome, hora e sala ([shadcn.io Class Timetable](https://www.shadcn.io/blocks/calendar-class-timetable), PRO: só visual), no lugar de faixas por turno (escondem a duração); celular, faixa de dias com um ponto por aula e a lista do dia em cartões ([shadcn.io Compact Week](https://www.shadcn.io/blocks/calendar-compact-week), PRO: só visual), no lugar da grade rolando de lado.
- **Feito na T07 da B2 (15/12):** `WeekGrid` (cor por cadeira, sábado só com aula, hoje destacado, choque com borda vermelha e coluna dividida), `PendingSchedules`, página com os estados matrícula não confirmada (`TaskCard` que abre a folha da matrícula ali mesmo), fora do período (aviso e as cadeiras do próximo semestre do plano), semana vazia e aviso de choque no topo.
- **Grade refeita (15/12), a pedido:** estilo e comportamento da semana do [ReUI Event Calendar](https://reui.io/components/event-calendar) (régua com linhas contínuas, "Seg 14" com hoje num círculo, linha de agora) e do Class Timetable (nome, sala e professor; etiqueta "Agora"); régua cortada uma hora antes e depois das aulas; choque com borda vermelha tracejada sem perder a cor da cadeira.
- **Feito na T08 da B2 (15/12):** escolhas do usuário: o campo "Código do SIGAA" preenche as linhas de aula (dia, início, fim, sala), que seguem editáveis, como no editor de evento do Google Agenda; "Colar a lista" e "Exportar para a agenda" no topo da página. Peças: `ScheduleInput`, `ScheduleSheet` (professor, choque antes de salvar, remover), `SchedulePasteSheet` (encontradas e de fora, salvar tudo).

### `/institutions/:slug` (a universidade)

- **Objetivo:** a pessoa acha o curso dela dentro da universidade.
- **Ação principal:** abrir um curso.
- **Seções, em ordem:**

| # | Seção | Componentes | Notas |
|---|---|---|---|
| 1 | `LandingHeader` | o mesmo da `/` | |
| 2 | `InstitutionHero` | sigla grande, nome, cidade/UF, categoria (federal, estadual…), nº de cursos e campi | `Breadcrumb` discreto: Início › UFC |
| 3 | `CourseFinder` | `Input` de busca + filtros (`Select` de campus, grau, turno) | a busca filtra na hora, sem botão; aceita sem acento ("computacao") |
| 4 | `CourseList` | `CourseCard` agrupados por campus | grupo com cabeçalho do campus e contagem; no celular, grupos recolhíveis |
| 5 | `InstitutionAbout` | fonte dos dados desta universidade, data da última atualização | liga para `/transparency/data` |

- **Estados:** carregando (`Skeleton` dos cartões); busca sem resultado ("não achou o curso?" com pedido de inclusão); universidade inexistente → página "não encontrado" com a busca de universidades.
- **Celular × computador:** no celular, filtros num `Sheet` aberto por um botão "Filtrar"; no computador, filtros em linha acima da lista e cartões em 3 colunas.
- **Referências escolhidas (13/12):** herói com título em dois tons e linha de números com fio em cima ([Tailark Dusk Stats](https://tailark.com/blocks/dusk/stats), gratuito); barra de busca com título e contagem, busca, agrupar e `Select` numa linha só ([shadcn/studio Datatable Grouping 01](https://shadcnstudio.com/blocks/datatable/datatable-grouping), pago: só referência visual); cartões discretos em grade de 3 colunas ([Tailark Quartz Integrations](https://tailark.com/blocks/quartz/integrations), pago: só referência visual).

### `/institutions/:slug/courses/:course` (o curso)

- **Objetivo:** a pessoa entende como é o curso (duração, cadeiras, pré-requisitos) e decide planejar.
- **Ação principal:** "Planejar este curso" (→ `/app/new?course=…&curriculum=…`).
- **Seções, em ordem:**

| # | Seção | Componentes | Notas |
|---|---|---|---|
| 1 | `LandingHeader` | o mesmo da `/` | |
| 2 | `CourseHero` | nome, universidade e campus, grau, turno, modalidade, `Button` "Planejar este curso" | o botão fica fixo embaixo no celular ao rolar |
| 3 | `CourseFacts` | `Card`s com duração (semestres), carga total, obrigatórias, optativas, atividades | números grandes, como no topo do app |
| 4 | `CurriculumPicker` | estruturas do curso (`?curriculum=`) | a atual vem selecionada; trocar muda a URL |
| 5 | `CourseTabs` | `Tabs`: Semestres, Mapa de pré-requisitos, Optativas e trilhas | |
| 5a | Semestres | `TermColumn` por semestre com `ComponentChip` (modo leitura) | tocar numa cadeira abre `ComponentSheet` só de leitura (ementa resumida, carga, pré-requisitos, o que libera) |
| 5b | Mapa de pré-requisitos | `PrerequisiteMap` | destaca o caminho crítico; tocar numa cadeira destaca o que ela exige e libera |
| 5c | Optativas e trilhas | grupos de optativas e trilhas com suas cadeiras | |
| 6 | `CourseNotes` | pré-requisitos sugeridos (não oficiais) quando o curso não tem PPC publicado; fonte e versão | aviso honesto, com `Alert` |
| 7 | `FinalCta` | "Planejar este curso" | |

- **SEO:** título e descrição próprios ("Grade de Engenharia de Computação da UFC: cadeiras, pré-requisitos e duração"); é a página que as pessoas acham no Google.
- **Estados:** carregando; curso fora do catálogo → aviso "este curso saiu do catálogo em …" sem o botão de planejar; estrutura inexistente na URL → abre a atual com aviso.
- **Celular × computador:** os semestres ficam sempre na `TermTimeline` (no celular, deslizando para o lado; no computador, com setas); o mapa abre em tela cheia com zoom no celular.
- **Referências escolhidas (13/12):** duas colunas com o conteúdo à esquerda e um cartão fixo à direita com a estrutura e "Planejar este curso" ([shadcn/studio Product Overview 10](https://shadcnstudio.com/blocks/ecommerce/product-overview), pago: só referência visual); folha da cadeira com selo, título, linha de dados e listas "Exige" e "Libera" ([shadcn/studio Product Quick View 1](https://shadcnstudio.com/blocks/ecommerce/product-quick-view), pago: só referência visual). A API não tem ementa: a folha mostra carga, semestre, pré-requisitos e o que a cadeira libera.

### Modais

Regras comuns: no computador, `Dialog` centralizado; no celular, `Drawer` subindo de baixo (tela quase cheia). Abrem pela URL (`?auth=`, `?settings=`), então "voltar" do navegador fecha. Foco vai para o primeiro campo; `Esc` fecha; ao fechar, o foco volta para o botão que abriu. Erros do formulário aparecem embaixo do campo (`Form`), erros gerais num `Alert` no topo. Sucessos rápidos em `Sonner`.

#### Login (`?auth=`)

- **Objetivo:** entrar ou criar conta sem perder o que estava fazendo.
- **Ação principal:** "Entrar com Google" quando ligado (menos atrito); senão, o botão do formulário.

| Tela | Conteúdo | Notas |
|---|---|---|
| `login` | `Button` "Entrar com Google", `Separator` "ou", e-mail, senha (com mostrar/ocultar), "Entrar"; links "Esqueci a senha" e "Criar conta" | |
| `signup` | Google, nome, e-mail, senha com indicador de força simples, caixa obrigatória "Li e aceito os Termos de uso e a Política de privacidade" (links em nova aba), "Criar conta" | vindo do "Salvar" do rascunho, o título muda para "Salve seu plano" e explica que o rascunho vira o plano |
| `forgot` | e-mail, "Enviar link" → estado "Enviamos um link para …" com "reenviar" depois de 60 s | resposta igual para e-mail que não existe |
| `reset` | nova senha, "Criar nova senha" → vai para `login` com aviso de sucesso | token inválido: texto + "pedir novo link" |
| `consent` | caixa obrigatória com os dois links e "Continuar"; sem fechar e sem clicar fora | abre sozinho quando o `/me` diz `consentRequired` (primeiro login pelo Google ou texto novo) |
| `confirm` | carregando → "E-mail confirmado" ou "link inválido" + "reenviar" | abre sozinho pelo link do e-mail |

- **Estados:** enviando (botão com `Spinner`, campos travados); erro de credencial (mensagem genérica no `Alert`); Google com erro (`?error=google`) no `Alert`.
- **Depois de entrar:** fecha e fica na mesma página; se veio do "Salvar", o rascunho é salvo e aparece o `Sonner` "Plano salvo".
- **Referências escolhidas (13/12):** cartão centrado com Google em cima, separador "ou continue com", "Esqueci a senha" ao lado do rótulo da senha, link para criar conta e linha de termos embaixo ([shadcn-vue login-03](https://www.shadcn-vue.com/blocks/login), MIT). Abre no `Dialog`; no celular, ocupa a largura e fica presa ao rodapé.
- **Variação escolhida (13/12, troca o visual da linha acima):** janela dividida. À esquerda, painel na cor primária com o traçado do logo, a frase "Do primeiro semestre à formatura, num plano só." e três vantagens da conta; à direita, o formulário. Usada em **entrar** e **criar conta** (largura `3xl`). Esqueci a senha, nova senha, confirmar e-mail e aceite ficam numa janela estreita, sem o painel. No celular, entrar e criar conta ocupam a tela toda, com o painel reduzido a uma faixa no topo (X, traçado do logo e a frase) e campos de 48 px; as janelas estreitas continuam presas ao rodapé. Todo campo tem texto de exemplo (nome, e-mail, senha).

#### Configurações (`?settings=`)

- **Objetivo:** ajustar a conta sem sair do app.
- **Formato:** `Dialog` largo com `Tabs` verticais no computador (lista de seções à esquerda) e lista de seções → tela da seção no celular.

| Seção | Conteúdo | Parte |
|---|---|---|
| Conta | `Avatar` com iniciais, nome (salvar), e-mail com situação da confirmação e "reenviar" | A2 |
| Conta (fim) | "Seus dados" (baixar o JSON) e "Excluir conta" (confirma com a senha, ou digitando EXCLUIR quem só entra pelo Google; arquiva por 30 dias, e entrar de novo mostra o aviso para manter a conta) | A3 |
| Segurança | trocar senha (atual + nova) ou, sem senha, "criar senha" pelo link; Google ligado ou não | A2 |
| Dados | exportar o plano (PDF, agenda `.ics`) | depois |
| Notificações | lembretes de início e fim de semestre (`Switch`) | B |
| Perfil público | ligar, escolher blocos, endereço `/u/…`, ver como os outros veem | D |

- **Estados:** salvando por seção (não trava o modal todo); sucesso em `Sonner`; erro embaixo do campo.

#### Compartilhar (no `/app`)

- **Objetivo:** mandar o plano para alguém em dois toques.
- **Ação principal:** "Copiar link".

| # | Seção | Componentes | Notas |
|---|---|---|---|
| 1 | `ShareToggle` | `Switch` "Link ligado" | desligado: o link mostra "não encontrado" |
| 2 | `ShareScope` | `RadioGroup`: só o progresso, ou progresso + plano semestre a semestre | nunca mostra reprovações, trancamentos, e-mail nem cenários (texto explicando) |
| 3 | `ShareLink` | endereço `/s/…`, "Copiar link", "Compartilhar" (menu nativo do celular) | |
| 4 | `ShareCard` | prévia do cartão em imagem (`ProgressRing`, `GraduationForecast`, curso), "Baixar imagem" | para mandar ou postar |

- **Estados:** gerando o link (primeira vez); copiado (`Sonner`).

### Admin

Identidade de ferramenta: densa, legível, previsível. Mesma paleta e tipografia, com menos cor (cor só para situação: ativa, falhou, fora do catálogo).

**Layout comum (`AdminShell`):** `Sidebar` do shadcn recolhível com Painel, Usuários, Importações, Catálogo, Calendário e Auditoria (só superuser); no rodapé dela, o usuário com menu (voltar ao site, configurações, sair). No topo do conteúdo, `Breadcrumb` e o título da página. No celular, a sidebar vira `Sheet` aberta por um botão de menu.

**Peças comuns:**

| Componente | Para que serve | Onde aparece |
|---|---|---|
| `AdminPageHeader` | título, descrição curta e ação principal da página | todas |
| `StatCard` | número grande com rótulo e variação | Painel |
| `AdminDataTable` | `DataTable` com busca, ordenação, paginação e ações por linha (`DropdownMenu`) | Usuários, Importações, Catálogo, Auditoria |
| `StatusBadge` | situação com cor fixa (ativa, bloqueada, concluída, falhou, fora do catálogo, atual) | tabelas |
| `ConfirmDialog` | confirmação de ação sensível, dizendo o que acontece | dar/tirar admin, bloquear, importar, apagar período |

**Páginas:**

| Rota | Ação principal | Seções |
|---|---|---|
| `/admin` (Painel) | — | `StatCard` × 4 (contas, alunos, admins, cursos); cartão da versão do catálogo com "Importar outra versão"; últimas 5 entradas da auditoria (só superuser) |
| `/admin/users` | — | `AdminDataTable`: pessoa (nome e e-mail), papéis, situação, e-mail confirmado, último acesso; ações (superuser): dar/tirar admin, bloquear/ativar, sempre com `ConfirmDialog`; filtros por papel e situação |
| `/admin/imports` | "Importar versão" (abre `Dialog` com o campo da versão e o aviso de que a próxima subida volta para `GRADUA_DATA_VERSION`) | `AdminDataTable`: versão, quando, situação, cursos, cadeiras; linha com falha mostra a mensagem num `Collapsible` |
| `/admin/catalog` | — | resumo (versão, cursos, cadeiras fora do catálogo); `AdminDataTable` de cursos com universidade, campus e estruturas como `StatusBadge`; filtro "só o que saiu"; link para a página pública do curso |
| `/admin/calendar` | "Novo período" (abre `Dialog`) | `Select` da universidade; lista de períodos como linha do tempo (o atual destacado); editar datas e apagar pelo menu da linha |
| `/admin/audit` | — | `AdminDataTable`: quando, quem, ação (com rótulo em português), alvo, detalhes; filtros por ação e pessoa |

- **Estados:** carregando (`Skeleton` da tabela com o número certo de colunas); tabela vazia com texto; sem permissão → volta ao início (middleware).
- **Celular × computador:** o admin é pensado para computador; no celular funciona com a sidebar em `Sheet` e tabelas com rolagem lateral, sem versão própria.

### `/s/:code` (plano compartilhado)

- **Objetivo:** quem recebe o link entende em segundos onde o aluno está no curso.
- **Ação principal:** para quem não tem conta, "Planejar o meu curso" (→ `/app/new?course=…`).
- **Seções:** cabeçalho mínimo (`Logo`, sem menu); `CourseStatus` com `ProgressRing`, `GraduationForecast`, curso e universidade, primeiro nome do aluno; se o aluno escolheu mostrar o plano, `TermTimeline` em modo leitura (sem folha de ações) e, se houver, a `WeekGrid` do semestre atual; rodapé "Feito com o Gradua Aí" + chamada.
- **Nunca aparece:** reprovações, trancamentos, e-mail, cenários.
- **Estados:** link desligado ou inexistente → "não encontrado" (sem dizer qual dos dois); `noindex`.
- **Pré-visualização em redes:** a imagem do link é o `ShareCard`.

### `/u/:username` (perfil acadêmico)

- **Objetivo:** o aluno se apresenta para estágio, pesquisa ou monitoria com o que já fez.
- **Ação principal:** para o visitante, nenhuma (é leitura); para o dono, "Editar perfil" (abre Configurações › Perfil público).
- **Seções, só as que o aluno ligou:** cabeçalho com nome, curso, universidade, ingresso, `ProgressRing` e formatura; trilha; cadeiras concluídas por área (`ComponentChip` compactos agrupados); atividades fora da sala (monitoria, iniciação científica, extensão) como lista com período; disponibilidade (estágio a partir de…, bolsa); selo "declarado pelo aluno" ou "conferido com o histórico oficial"; "Baixar PDF".
- **Estados:** perfil desligado ou inexistente → "não encontrado"; `noindex`.

### Páginas de conteúdo (`/institutional/*`, `/transparency/*`)

- **Objetivo:** responder dúvidas de confiança (quem faz, de onde vêm os dados, o que é guardado).
- **Layout comum (`ContentPage`):** `LandingHeader`, título e resumo, índice lateral no computador (âncoras das seções), texto com largura de leitura, `LandingFooter`.
- **Peças:** `Card` de destaque para números (cursos, instituições, versão do catálogo), `Alert` para avisos (pré-requisitos sugeridos), `Accordion` para perguntas frequentes.
- **Páginas:** Sobre, Como funciona (reaproveita o `Tutorial` da `/`), Novidades (lista com data e tipo), Contato; Dados (fonte, versão, licença), Privacidade, Termos, Cookies.

## 5. Ordem de construção do protótipo

O mapa está completo. O protótipo (branch `ui-ux`, modo mock) segue a ordem do [04-ui-ux.md](04-ui-ux.md), seção 6:

1. Base: shadcn-vue instalado, tema com as nossas cores, `/ui` com a camada 1.
2. Curadoria de blocks e camada 2: os blocks escolhidos e os componentes de domínio no `/ui`, com todos os estados, aprovados antes das telas.
3. Layouts: landing, app, admin, conteúdo.
4. Landing: `/`, universidade, curso.
5. App: `/app/new`, `/app`, `/app/week`.
6. Modais.
7. Admin.
8. Compartilhado, perfil e conteúdo.

## 6. Decisões para conferir

1. As quatro camadas e as regras da seção 1 (principalmente: componente de domínio só com uso em duas ou mais telas).
2. `ComponentChip` e `TermColumn` como as peças centrais, iguais em todo o produto.
3. Na `/`, a ordem: herói com busca → universidades → tutorial → destaques → confiança → chamada final.
4. No `/app`, a linha do tempo abrindo no semestre atual, com os passados à esquerda.
5. O `/planner` e os componentes `plan/*` saem; as ideias vão para o app.

Segunda leva:
6. Criar o plano em 5 passos, um por tela; o passo 3 some quando há uma estrutura só.
7. Guia do primeiro uso com três dicas, só uma vez.
8. "Colar do SIGAA" aceitando vários horários de uma vez (comprovante de matrícula).
9. No celular, a Minha semana mostra um dia por vez, com a faixa da semana no topo.

Terceira leva:
10. Cursos da universidade agrupados por campus, com busca que filtra na hora.
11. Página do curso em abas (Semestres, Mapa, Optativas e trilhas), com a cadeira abrindo a mesma folha do app em modo leitura.
12. "Planejar este curso" fixo embaixo no celular; curso fora do catálogo sem o botão.

Quarta leva:
13. Modais viram `Drawer` de baixo no celular e abrem pela URL (o "voltar" fecha).
14. "Entrar com Google" como primeira opção quando ligado.
15. Cadastro vindo do "Salvar" do rascunho com título e texto próprios ("Salve seu plano").
16. Configurações → Conta ganha, no fim, "Seus dados" e "Excluir conta" na A3; excluir pede a senha, ou EXCLUIR para quem só entra pelo Google.

Quinta leva:
17. Admin com `Sidebar` do shadcn e cor só para situação.
18. Toda ação sensível do admin passa por `ConfirmDialog` dizendo o que acontece.
19. Calendário como linha do tempo de períodos, com o atual destacado.
20. Admin pensado para computador; no celular, só funcional.

Sexta leva:
21. Plano compartilhado mostra o primeiro nome do aluno e, se ele quiser, a grade da semana.
22. Link desligado e link inexistente respondem igual ("não encontrado").
23. Perfil mostra só os blocos que o aluno ligou; o dono vê "Editar perfil".
24. Páginas de conteúdo com layout único (índice lateral, largura de leitura); "Como funciona" reaproveita o tutorial da `/`.
