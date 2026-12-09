# Gradua Aí: UI/UX

Data: 09/12/2026. Status: em revisão.
Base: [01-produto.md](01-produto.md) (pilares 6.1, fluxos 6.2, rotas 6.3).

## 1. Por que esta etapa

O backend das partes A1 e A2 está pronto, mas o frontend foi montado tela a tela, com componentes feitos à mão, e o resultado ficou ruim (decisão do usuário, 09/12). Esta etapa desenha a interface do produto inteiro antes de seguir construindo telas.

**Onde entra no ciclo:** depois do modelo lógico e antes das specs. Para A1 e A2, que já existem, as telas são refeitas a partir daqui. Da A3 em diante, cada spec aponta para as telas desenhadas aqui.

**Como:** no próprio frontend (Nuxt), com dados mockados, em vez do Figma (decisão do usuário, 09/12). O desenho já é a tela de verdade; ligar na API depois só troca o composable. O Figma fica só para comparar ideias soltas, quando ajudar.

**Ritmo:** devagar, uma parte por vez. Para cada parte: referências → proposta → revisão do usuário → aprovação.

## 2. O que fica e o que muda

**Fica (decisão do usuário, 09/12):**
- Cores: petróleo `#0f4c5c` (marca), laranja `#f28c28` (destaque), verde `#2a9d8f` (concluído), cinzas de apoio (`canvas`, `line`, `muted`, `ink`).
- Tipografia: Space Grotesk nos títulos, Inter no texto.

**Muda:**
- **Componentes:** botões, campos, selects, modais, menus, abas, tabelas, avisos, badges, estados vazios e de carregamento passam a vir de uma base única (seção 3).
- **Layout:** estrutura das páginas, espaçamento, cabeçalho, rodapé, área do aluno e painel do admin.
- **Fluxos:** o caminho do aluno de uma tela para outra (seção 5), com estados de carregando, vazio e erro em todas as telas.

## 3. Base de componentes: avaliação

| Opção | Como é | A favor | Contra |
|---|---|---|---|
| **shadcn-vue** | componentes copiados para dentro do projeto, sobre o Reka UI, estilizados com Tailwind | o código é nosso (mudamos o que quiser); acessível (teclado, foco, leitores de tela); usa Tailwind v4 e variáveis de cor, que recebem as nossas cores; ícones Lucide, que já usamos | os componentes vêm em HTML, não em Pug (nossas páginas continuam em Pug); atualizar exige copiar de novo |
| **Nuxt UI** | biblioteca pronta da equipe do Nuxt, também sobre o Reka UI | integração direta com o Nuxt, muitos componentes prontos | visual próprio mais difícil de fugir; mudar a fundo exige brigar com a biblioteca |
| **PrimeVue** | biblioteca grande e completa | tabelas e formulários avançados | pesada, visual de "sistema corporativo", tema longe do nosso |
| **Continuar à mão** | o que temos hoje | nenhuma dependência | foi o que deu errado: cada componente com comportamento e acabamento diferentes |

**Escolhido: shadcn-vue** (decisão do usuário, 09/12). Além dos componentes, há muitas referências de qualidade feitas com ele (sites, bibliotecas e os "blocks": seções prontas de landing, painel, login, calendário), que servem de ponto de partida e de régua de acabamento. O código fica no projeto, recebe as nossas cores e tipografia sem esforço e resolve acessibilidade, que hoje está fraca. O Pug continua nas páginas e nos componentes nossos; os da base ficam em HTML, numa pasta própria (`components/ui/`), sem misturar.

A confirmar no protótipo da base (seção 6, passo 1): instalação com Nuxt 4 e Tailwind v4, uso dentro de templates Pug e o tamanho final do site.

## 4. Mapa de telas

Três áreas com identidades diferentes (ver [01-produto.md](01-produto.md), 6.3): **landing** com cara de site, **app** com cara de app (poucas telas, cartões, folhas por baixo, sem menu lateral), **admin** com cara de ferramenta (menu lateral e tabelas). Todas as telas têm os estados: carregando, vazio, erro e, quando couber, sem permissão.

### Landing (público)

| Rota | O que mostra | Parte |
|---|---|---|
| `/` | universidades catalogadas, como no Coursicle; tutorial de alta qualidade (o app de verdade em movimento); "Começar meu plano" | A1 |
| `/institutions/:slug` | a universidade: campi e cursos com busca | A1 |
| `/institutions/:slug/courses/:course` | o curso: estrutura (`?curriculum=`), cadeiras por semestre, mapa de pré-requisitos; "Planejar este curso" | A1 |
| `/s/:code` | plano compartilhado, só leitura | D |
| `/u/:username` | perfil acadêmico, só leitura | D |
| `/institutional/*`, `/transparency/*` | páginas de conteúdo | A1 |

### App (aluno)

| Rota | O que mostra | Parte |
|---|---|---|
| `/app/start` | criar o plano: universidade → curso → estrutura → ingresso → o que já cursou (atalho "estou no Nº semestre") → plano gerado; guia passo a passo no primeiro uso | A3 |
| `/app` | **Meu curso:** anel de progresso e formatura no topo (tocar abre os detalhes por grupo); cartão da pendência do momento (confirmar matrícula, "Como foi?"); linha do tempo dos semestres deslizando de lado (passados em verde = histórico, atual = "agora", futuros = plano); tocar numa cadeira abre uma folha com fixar, adiar, tirar, pré-requisitos e resultado; "E se?" liga o modo simulação na mesma tela, com a formatura comparada; "Compartilhar" abre modal | A3, B, C, D |
| `/app/week` | **Minha semana:** grade de horários do semestre atual, uma cor por cadeira (a mesma da linha do tempo); "Colar do SIGAA"; choque de horário em destaque; exportar para a agenda | B |

Navegação: no celular, barra embaixo com Curso e Semana; no computador, a mesma tela mais larga (a linha do tempo mostra mais semestres e a folha da cadeira abre ao lado).

### Admin

| Rota | O que mostra | Parte |
|---|---|---|
| `/admin` | números agregados e versão do catálogo | A2 |
| `/admin/users` | contas, papéis, bloqueio | A2 |
| `/admin/imports` | versões do catálogo e importar | A2 |
| `/admin/catalog` | catálogo, só leitura, com o que saiu | A2 |
| `/admin/calendar` | períodos letivos por instituição | A2 |
| `/admin/audit` | auditoria (superuser) | A2 |

### Modais

| Modal | O que mostra | Parte |
|---|---|---|
| login (`?auth=`) | entrar, criar conta, esqueci a senha, nova senha, confirmar e-mail | A2 |
| configurações (`?settings=`) | conta, segurança; depois perfil público (D), notificações (B) | A2, B, D |
| compartilhar | link, o que aparece, desativar; cartão em imagem | D |

## 5. Fluxos a desenhar

Os fluxos do produto (6.2), cada um como sequência de telas a aprovar:

0. **Sem conta:** `/` → universidade → curso → "Planejar este curso" → `/app/start` → "Salvar" → cadastro → o rascunho vira o plano.
1. **Primeiro acesso:** cadastro → instituição, curso, estrutura, ingresso → o que já cursou → plano gerado → ajustes.
2. **Ciclo do semestre:** cartão no início ("Em que você se matriculou?") → horários na Minha semana → cartão no fim ("Como foi?") → o plano recalcula → o que mudou.
3. **Ajustar:** fixar, adiar, tirar cadeira; trocar trilha, carga ou limite.
4. **E se?:** criar cenário → alterar → comparar → descartar ou promover.
5. **Mudar de estrutura ou de curso:** cenário na estrutura nova, com o que foi aproveitado.
6. **Conta:** configurações, exportar, excluir.
7. **Compartilhar:** gerar link, escolher o que aparece, desativar; cartão em imagem.
8. **Perfil acadêmico:** ligar, escolher blocos, ver como os outros veem.
9. **Admin:** do painel a cada operação.

## 6. Como vai ser o protótipo

- **Branch `ui-ux`**, a partir do `main`.
- **Modo mock:** com `GRADUA_MOCK=true`, os composables de `composables/api/` devolvem dados de `mocks/` em vez de chamar a API. Os mocks usam os mesmos tipos de `types/gradua.ts`, então ligar na API depois não muda as telas. Sem a variável, o site chama a API como hoje.
- **Rota `/ui`**, só fora de produção: catálogo dos componentes da base com as nossas cores, para aprovar antes das telas.
- **Lógica nos composables**, telas só com o template (padrão já combinado).
- **Revisão:** o usuário abre `localhost:3001` e navega; cada parte só segue com aprovação.

**Ordem das partes:**
1. **Base:** instalar a base de componentes, montar `/ui`, aprovar o acabamento.
2. **Estrutura:** layout da landing, layout do app (barra de baixo no celular), layout do admin.
3. **Landing:** primeira página com universidades e tutorial, universidade, curso.
4. **Login e configurações.**
5. **App:** criar o plano, Meu curso (linha do tempo, folha da cadeira, modo simulação), Minha semana.
6. **Compartilhar e perfil.**
7. **Admin.**

Para cada parte, um registro curto neste documento: referências vistas, decisões e o que foi aprovado.

## 7. Referências

- **Stellic:** modelo do núcleo (plano por semestre, progresso, "e se").
- **Coursicle:** primeira página com as universidades; app centrado na grade da semana (vistas de 3 dias, 5 dias, semana, mês), visual leve voltado para estudantes. Não planeja o curso inteiro.
- **Stellic:** além do plano e do "e se", gera a grade semanal a partir do plano e avisa problemas do plano ("plan warnings").
- **shadcn blocks** e sites feitos com shadcn: régua de acabamento.
- A completar com o usuário a cada parte.

## 8. Decisões para conferir

1. Componentes do shadcn-vue em HTML numa pasta própria (`components/ui/`), o resto em Pug.
2. Modo mock por variável `GRADUA_MOCK`, em vez de páginas duplicadas.
3. Rota `/ui` como catálogo de componentes, fora de produção.
4. Ordem das partes (seção 6): base e estrutura primeiro, admin por último.

## 9. Andamento (branch `ui-ux`)

**Feito:**
- Base shadcn-vue (estilo Vega) em `app/components/ui`; tema só em `app/assets/css/theme.css`, no formato do tweakcn (trocar o `:root` troca o site). O nosso laranja se chama `highlight`.
- Catálogo `/ui` (só com `GRADUA_UI_CATALOG=true`) e modo mock `GRADUA_MOCK` (mocks em `app/mocks/`); os dois ligados no `docker-compose.yml` local.
- MCP do shadcn-vue em `.mcp.json` (abrir o Claude Code dentro de `gradua-ai`).
- Landing `/` completa: header em pílula, herói, universidades, tutorial, destaques, faixa de confiança, chamada final e footer (`app/components/landing/`, lógica em `useLanding.ts` e `useSiteHeader.ts`).

**Como trabalhamos a UI:** nenhuma tela do zero. Para cada seção, levantar 2–3 blocks de referência (shadcn-ui-blocks, shadcnblocks, shadcnuikit, shadcnstudio…), mostrar com link, o usuário escolhe; blocks grátis podem ser adaptados, pagos só como referência visual (não copiar o código).

**Próximo:**
1. Decidir a `SiteUpdateBar` (proposta: tirar e virar selo no herói).
2. Conferir a landing no navegador e ajustar.
3. App: componentes de domínio no `/ui`, depois `/app/start` e `/app` (ordem no `05-ui-mapa.md`).
