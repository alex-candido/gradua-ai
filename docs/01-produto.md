# Gradua Aí: documento do produto

Data: 11/12/2026. Status: em revisão (conta para ver e salvar o plano, decisão de 11/12; rascunho na API, 14/12; excluir arquiva por 30 dias, 15/12).
Origem: brainstorming de 09/12/2026, a partir do Integra Universidade (`projects/integra-universidade`).

## 1. O que é e por quê

O Gradua Aí é uma ferramenta de planejamento acadêmico para alunos de graduação. O aluno cria uma conta, escolhe o curso e mantém um plano de estudos que o acompanha do primeiro ao último semestre: ele monta, acompanha, edita e gerencia o plano, e pode mostrar a própria trajetória a quem precisa avaliá-la.

O Integra Universidade resolve uma pergunta pontual ("quanto falta para eu me formar?") e o aluno não tem motivo para voltar. O Gradua Aí existe para ser usado ao longo do curso inteiro. O ciclo do semestre (planejar, cursar, registrar o resultado, recalcular) é o que faz o aluno voltar.

O modelo segue o que os planejadores acadêmicos americanos já validaram (Stellic, nas universidades dos EUA), com uma diferença: lá a universidade compra o sistema; aqui o cliente é o aluno, de graça, em várias instituições.

## 2. Para quem

- **Aluno de graduação** (usuário principal). Começa pela UFC; o escopo de instituições é o Ceará.
- **Quem lê o perfil público do aluno** (sem conta): o **recrutador de estágio** (quando ele se forma, o que já sabe, se está disponível) e o **professor que escolhe bolsista ou monitor** (se já cursou os pré-requisitos, se já fez pesquisa ou monitoria).
- **Visitante sem conta:** consulta universidades e cursos e responde as perguntas do criar o plano; para ver e guardar o plano, cria a conta.

## 3. Objetivos, não objetivos e antiobjetivos

**Objetivos**
- O aluno mantém um plano salvo que se recalcula a cada semestre com o que realmente aconteceu.
- O aluno simula cenários ("e se?") sem estragar o plano principal.
- O aluno compartilha o plano e um perfil acadêmico por link.
- Útil desde o primeiro aluno, sem depender de a turma inteira usar.

**Não objetivos (por enquanto)**
- Busca de alunos por empresas ou professores (o perfil só é visto por quem recebe o link).
- Rede social com pessoas: perfil navegável, feed, seguir, chat.
- Visão do coordenador ou da universidade.
- Ser registro oficial: o SIGAA continua sendo a fonte oficial; o Gradua Aí planeja.
- Notas, IRA e coeficientes.

**Antiobjetivos (seria um fracasso mesmo funcionando)**
- Expor o aluno: reprovações, notas ou e-mail aparecendo para terceiros.
- Dados inventados: todo dado de curso vem de fonte pública (hoje o repositório `dados-curriculares`).
- O aluno precisar marcar tudo de novo todo semestre: registrar o semestre tem que levar poucos minutos.
- Um produto que só vale com muita gente usando (o "social" vazio).

## 4. Restrições

- **Dados:** o catálogo (instituições, cursos, estruturas, cadeiras, pré-requisitos, equivalências, trilhas) vem do repositório público `alex-candido/dados-curriculares`, como no Integra.
- **LGPD:** a conta guarda dados pessoais e acadêmicos. O aluno pode exportar e excluir tudo (excluir arquiva a conta por 30 dias, para dar tempo de voltar atrás; depois, tudo é apagado). Dados agregados só anônimos e com consentimento.
- **Hospedagem:** Vercel e Neon, como o Integra. O plano Hobby da Vercel é só para uso não comercial, o que serve ao MVP gratuito; se um dia houver cobrança, o plano muda antes.
- **Equipe:** uma pessoa mantém o produto. Nada que exija moderação de conteúdo ou atendimento constante.
- **Nome:** Gradua Aí. Domínios `graduaai.com.br`, `.com` e `.app` estavam livres em 09/12/2026. A marca ainda não foi consultada no INPI.

## 5. Referências

- **Stellic** (planejador das universidades dos EUA): plano por semestre, conferência de pré-requisitos, progresso no curso ("auditoria"), cenários "e se". É o modelo do núcleo.
- **Coursicle** (app de estudantes dos EUA): o social que funciona fica preso a uma disciplina (chat por disciplina, compartilhar a grade), sem feed. Referência para um social futuro, se houver.
- **Brasil:** vários TCCs (PlaneJá/UFCG, MinhaGrade/Faccat, UFRGS, UFF, UFSC) e o "plano de estudos" do próprio SIGAA da UFC. O espaço está aberto, mas o Gradua Aí precisa ser claramente melhor que o plano do SIGAA.
- **MEC, app Jornada do Estudante:** guarda o histórico do aluno via gov.br. Possível fonte futura para importar o histórico.

## 6. O produto

### 6.1 Os quatro pilares

1. **Plano:** os semestres até a formatura, com as cadeiras de cada um; confere pré-requisitos e carga.
2. **Progresso:** quanto falta por grupo de horas (obrigatórias, optativas, atividades) e o que cada cadeira cumpre.
3. **Acompanhamento:** cada semestre passa por planejado → em curso → concluído; ao concluir, o aluno registra o resultado de cada cadeira e o plano se recalcula.
4. **E se?:** cenários copiados do plano principal, para simular sem estragá-lo.

### 6.2 Fluxos do aluno

**0. Sem conta.** Escolhe a universidade e o curso, entra no app (`/app/new`), marca o que já cursou e gera o plano. Para ver e salvar o plano, cria a conta (conta no fim, decisão de 11/12); até lá, as respostas ficam num rascunho na API, ligado ao navegador (decisão de 14/12).

**1. Primeiro acesso.** Cria a conta → escolhe instituição, curso, estrutura curricular e semestre de ingresso → marca o que já cursou (atalho "estou no Nº semestre", que marca tudo até o anterior, e depois ajusta) → o plano é gerado → ajusta trilha, carga e cadeiras → este é o plano principal.

**2. Ciclo do semestre.**
- Início: "Em que você se matriculou?" O aluno confirma ou corrige o planejado; se mudou, o plano se recalcula.
- Fim: "Como foi?" Para cada cadeira: aprovado, reprovado ou trancado; mais as horas de atividades. O plano se recalcula e mostra o que mudou ("a formatura passou de 2030.1 para 2030.2").
- Grade da semana (decisão do usuário, 09/12): depois de confirmar a matrícula, o aluno põe os horários de cada cadeira (clicando na grade ou colando o código de horário do SIGAA, ex.: `24M12`), com sala e professor opcionais. O app avisa choque de horário e exporta as aulas para a agenda (`.ics`) até o fim do semestre.
- O Gradua Aí conhece as datas do calendário da instituição e lembra o aluno no início e no fim do semestre (no site primeiro; e-mail depois).

**3. Ajustar a qualquer momento.** Fixar uma cadeira num semestre (arrastando o cartão para a coluna do semestre, desde a C1), adiar ou tirar do plano (optativa que não quer), trocar a trilha, mudar a carga ou o limite de cadeiras por semestre. Tudo fica salvo.

**4. E se?** Cria um cenário a partir do plano principal → altera → compara a formatura com a do principal → descarta, ou torna o cenário o novo principal.

**5. Mudança de estrutura ou de curso.** O Gradua Aí monta um cenário na estrutura (ou no curso) nova, aproveitando o que já foi cursado pelas equivalências. O aluno compara e decide.

**6. Conta.** Perfil, exportar o plano (PDF, calendário `.ics`), excluir a conta com todos os dados (fica arquivada por 30 dias; entrar de novo nesse prazo permite mantê-la).

**7. Compartilhar o plano.** Gera um link só de leitura (`/s/<código>`), sem precisar de conta para abrir. O aluno escolhe mostrar só o progresso ou também o plano semestre a semestre. Nunca aparecem reprovações, trancamentos, e-mail ou cenários. O link é ao vivo e pode ser desativado. Há também um cartão em imagem para mandar ou postar.

**8. Perfil acadêmico.** Página pública por link (`/u/<nome>`), desligada até o aluno ligar, com os blocos que ele escolher:
- curso, instituição, ingresso, % concluído e formatura prevista;
- trilha;
- cadeiras concluídas, agrupadas por área;
- atividades fora da sala (monitoria, iniciação científica, extensão);
- disponibilidade (estágio a partir de tal semestre, bolsa de pesquisa).

Sem notas, IRA, reprovações nem e-mail. Exporta em PDF. Mostra "declarado pelo aluno" até ele importar o histórico do SIGAA, quando ganha o selo "conferido com o histórico oficial".

**9. Importar o histórico (depois).** O aluno envia o histórico do SIGAA (PDF com código de autenticação); o Gradua Aí preenche o que foi cursado e confere a autenticidade.

### 6.3 Áreas e rotas (decisão do usuário, 09/12, revista no mesmo dia)

Três áreas, cada uma com um papel e uma identidade visual:

| Área | Para quem | Papel | Visual |
|---|---|---|---|
| **Landing** | quem ainda não conhece | apresentar, ensinar (tutorial) e mostrar o catálogo; ser achada no Google | site |
| **App** (`/app`) | o aluno | criar e acompanhar o plano | app: poucas telas, cartões, folhas por baixo, sem menu lateral |
| **Admin** (`/admin`) | a equipe | operar o sistema | ferramenta: menu lateral e tabelas |

**Regra:** o catálogo é para ver (landing, público); o plano é para fazer (só no app). Não há planejador na landing: o `/planner` do Integra deixa de existir.

**Ponto de partida:** sempre `/app/new`, por duas portas: "Começar meu plano" na primeira página, ou "Planejar este curso" na página do curso (`/app/new?course=...`, pulando a escolha do curso). O `/app/new` funciona sem conta (as respostas ficam num rascunho na API, ligado ao navegador); ao gerar o plano, "Salvar meu plano" pede o cadastro. O resto do app (`/app`, `/app/week`) exige conta.

Rotas em inglês, textos em português.

| Rota | Acesso | Página |
|---|---|---|
| `/` | público | universidades catalogadas (como o Coursicle) e tutorial |
| `/institutions/:slug` | público | a universidade: campi e cursos |
| `/institutions/:slug/courses/:course` | público | o curso: estrutura (`?curriculum=`), cadeiras, mapa de pré-requisitos; "Planejar este curso" |
| `/s/:code` | público | plano compartilhado, só leitura |
| `/u/:username` | público | perfil acadêmico, só leitura |
| `/institutional/*` | público | sobre, como funciona, novidades, contato |
| `/transparency/*` | público | dados, privacidade, termos, cookies |
| `/app` | aluno (com conta) | **Meu curso:** progresso e formatura no topo, pendência do momento, linha do tempo dos semestres (passados = histórico, atual, futuros = plano); tocar numa cadeira abre as ações; "E se?" liga o modo simulação na mesma tela |
| `/app/week` | aluno | **Minha semana:** grade de horários do semestre atual |
| `/app/new` | qualquer pessoa; conta pedida no fim | criar o plano (primeiro acesso) |
| `/admin` | admin | painel com números agregados |
| `/admin/users` | admin | contas (sem acesso aos planos) |
| `/admin/imports` | admin | versões do catálogo |
| `/admin/catalog` | admin | catálogo, só leitura |
| `/admin/calendar` | admin | períodos letivos |
| `/admin/audit` | superuser | auditoria |

Modais: login (`?auth=login|signup|forgot|reset|confirm`), em qualquer página; configurações (conta, segurança; depois perfil público, notificações); compartilhar (no app).

Regras: página privada sem login abre o modal de login e volta para ela; papel sem acesso volta para o início; `/s/` e `/u/` com `noindex`; link desativado ou perfil desligado mostram "não encontrado".

## 7. Abordagens consideradas (ordem de construção)

| Caminho | Ordem | Troca |
|---|---|---|
| **1. Fundação primeiro (escolhido)** | conta → ciclo → E se? → compartilhar e perfil → histórico | o primeiro passo não aparece para quem já usa o Integra, mas tudo depende da conta e o ciclo chega cedo |
| 2. Ciclo sem conta | ciclo no navegador → conta → ... | valida rápido se o aluno volta, mas obriga a migrar dados do navegador para a conta |
| 3. Vitrine primeiro | conta → perfil → ciclo → ... | atrai gente cedo, mas o perfil fica desatualizado sem o ciclo |

Escolhido pelo usuário: **caminho 1**, porque tudo depende da conta e o ciclo do semestre é o que transforma a calculadora em ferramenta de acompanhamento.

### Partes, na ordem

| Parte | Entrega | Depende de |
|---|---|---|
| A1. Esqueleto e catálogo | projeto novo, catálogo importado, páginas públicas e `/planner` (o que o Integra faz hoje) | — |
| A2. Conta e acesso | cadastro, login (senha e Google), e-mails, papéis, admin, auditoria | A1 |
| A3. Plano salvo | primeiro acesso, plano principal guardado e ajustes, fluxos 0, 1, 3 e 6 | A2 |
| B. Ciclo do semestre | fluxo 2, estados do semestre, grade da semana, lembretes no site | A3 |
| C1. E se? e arrastar | fluxo 4, cenários salvos; arrastar a cadeira entre semestres no plano e no cenário (decisão do usuário, 15/12) | A |
| C2. Mudança de estrutura ou de curso | fluxo 5 | C1 |
| D. Compartilhar e perfil | fluxos 7 e 8 | A (melhor com B) |
| E. Importar o histórico | fluxo 9, selo "conferido" | A |

## 8. Projeto novo, aproveitando o Integra

O Gradua Aí é um projeto e um repositório novos (`projects/gradua-ai`), sem o histórico do Integra. Decisão do usuário: é outro produto.

**Aproveitado do Integra (copiado e revisado, não importado como dependência):**
- a importação do catálogo do `dados-curriculares` (`CatalogImporter`, `DatasetReader`, `DataImport`);
- o modelo do curso: instituição, campus, curso, estrutura, cadeira (disciplina/atividade), item da matriz, pré-requisitos, equivalências, trilhas;
- o cálculo de progresso, disponibilidade e plano (`ProgressService`, `AvailabilityService`, `StudyPlanService`, `TermPlanner`, regras de `Requirement`);
- o "E se?" e o mapa de pré-requisitos do frontend; telas e componentes que fizerem sentido;
- as convenções de código (seção 10).

**Novo:** usuário e autenticação, plano salvo, semestres com estado, registro de resultados, cenários, links de compartilhamento, perfil público, importação de histórico.

**O Integra continua no ar** sem mudanças até o lançamento do Gradua Aí. Depois o usuário decide se ele vira porta de entrada, redireciona ou sai do ar.

## 9. Ciclo de desenvolvimento

Cada etapa só começa com aprovação explícita do usuário ("sim", "pode seguir", "aprovado"). "Ótimo" ou "perfeito" não é aprovação. Documento aprovado que muda volta para "em revisão".

**Fase 1: definição do produto inteiro (antes de qualquer código)**
1. **Documento do produto** (este).
2. **Modelo conceitual:** as entidades do domínio (conceitos, agentes e atores reais), os relacionamentos com cardinalidade e o que deriva de cada entidade. Cobre o produto inteiro (partes A a E), para o banco não precisar ser redesenhado a cada parte. Sem tabelas nem colunas. Diagrama em Mermaid.
3. **Modelo lógico do banco:** tabelas, colunas, tipos, chaves, restrições (CHECK, UNIQUE), enums como número fixo com o significado de cada valor. Deriva do modelo conceitual aprovado. Diagrama ER em Mermaid.

**Fase 2: construção, uma parte por vez (A, B, C, D, E)**
4. **Spec da parte:** o que entra, regras, telas e rotas da API, citando o modelo lógico.
5. **Plano de implementação:** tarefas pequenas e verificáveis.
6. **Código com testes**, numa branch da parte.
7. **Revisão** e verificação (testes, build, conferência manual das telas).
8. **Preview na Vercel**, depois produção na branch `main`.

A Fase 1 pode ser revista durante a Fase 2: se uma parte mostrar que o modelo estava errado, o modelo volta para "em revisão" antes do código mudar.

**Onde ficam os documentos:** `docs/` do repositório do Gradua Aí, um arquivo por etapa da Fase 1 (`01-produto.md`, este, `02-modelo-conceitual.md`, `03-modelo-logico.md`) e uma pasta por parte para as specs e os planos.

## 10. Decisões de como construir

Decisões do usuário:
- Projeto e repositório novos, aproveitando o Integra.
- Ordem de construção: caminho 1.
- Ciclo: produto → modelo conceitual → modelo lógico → partes.
- Compartilhamento e perfil só por link.
- **Mesma base técnica do Integra:** Spring Boot 4 + Java 21 + Lombok, PostgreSQL 17 + Flyway, Nuxt 4 (SSR) + bun + Tailwind v4 + Vue com Pug, tudo em Docker; Vercel + Neon. Considerados: Django (menos verboso) e Nuxt completo (uma linguagem só); ficou o Java para aproveitar o núcleo do Integra sem reescrever.
- **Um curso ativo por conta:** ao mudar de curso, o anterior fica guardado como encerrado, com o histórico, e o que foi cursado é aproveitado no novo pelas equivalências. Duas graduações ao mesmo tempo ficam de fora.
- **MVP sem cobrança:** o Gradua Aí é gratuito; cobrança não entra no escopo e a hospedagem continua no plano gratuito até essa decisão existir.

Decisões minhas (podem ser corrigidas):
- **Mesmas convenções do Integra:** pacotes por camada (`model`, `repository`, `service`, `dto`, `controller`, `config`, com `support/`), nomes em inglês e textos em português, enums gravados como número fixo, uma migration por model, sem comentários no código (exceto CSVs, rotas dos controllers e migrations), configuração por variáveis de ambiente validadas na subida, commits em português `tipo(escopo): descrição`.
- **Pacote Java:** `br.com.graduaai`.
- **Login:** e-mail e senha + Google, com sessão no servidor (como decidido para o Integra). E-mails transacionais pelo Resend, depois do domínio.
- **Papéis e permissões (decisão do usuário, 09/12), igual ao BRZN:** `User → Role → Privilege` do Spring Security (`users`, `roles`, `privileges`, `users_roles`, `roles_privileges`), com os papéis `ROLE_STUDENT`, `ROLE_ADMIN` e `ROLE_SUPERUSER`, e auditoria das ações de admin e superuser. O superuser é criado na instalação, nunca pelo site.
- **Primeiro acesso no meio do curso:** marcação manual com o atalho "estou no Nº semestre"; importar o histórico só na parte E.
- **Calendário acadêmico:** datas de início e fim do semestre por instituição, cadastradas pelo administrador (a UFC publica o calendário).
- **Versões do catálogo:** os dados do aluno apontam para o catálogo pela chave natural (instituição + código da cadeira; curso + código da estrutura), nunca por id. Importar uma versão nova atualiza no lugar pelo código; nada que algum aluno usa é apagado: o que sumiu da fonte fica marcado como fora do catálogo e o aluno vê o aviso. Cadeira renomeada aparece com o nome novo.
- **Resultados de uma cadeira:** aprovado, reprovado, trancado e aproveitado (aproveitamento de estudos ou dispensa). Trancar o semestre inteiro é um estado do semestre. Cursar cadeira de fora da estrutura (de outro curso) entra como optativa livre, quando a estrutura permitir.
- **Prazo máximo:** o plano avisa quando a formatura prevista passa do prazo máximo de integralização da estrutura (o dado já existe no catálogo).
- **Perfil sem texto livre no começo:** atividades escolhidas de uma lista (monitoria, iniciação científica, extensão, estágio) com o semestre e a disciplina ou área quando couber; disponibilidade escolhida de opções (estágio a partir de tal semestre, bolsa de pesquisa). Texto livre fica para depois, junto com uma forma de denúncia.
- **Selo "conferido":** é melhor esforço. Se não for possível conferir a autenticidade do histórico com o SIGAA, o perfil continua "declarado pelo aluno" e a importação serve só para preencher o que foi cursado.

## 11. Deixado para quem constrói

- Detalhes visuais e de texto das telas (seguindo a identidade a definir para o Gradua Aí).
- Como o recálculo do plano preserva o que o aluno ajustou à mão.
- Formato do código curto dos links e do nome no perfil.
- Estratégia de testes de cada parte.

## 12. Fora do escopo, guardado para depois

- Busca de perfis por empresas e professores.
- Social com pessoas (no formato Coursicle: por disciplina e opcional), só se houver alunos suficientes.
- Números coletivos anônimos ("42 alunos do seu curso planejam Cálculo II em 2027.1"), com consentimento.
- Atividades complementares por categoria (depende do regulamento extraído no `dados-curriculares`).
- Outras instituições do Ceará (UFCA, UNILAB, UECE, IFCE, Unifor), conforme o `dados-curriculares` crescer.
