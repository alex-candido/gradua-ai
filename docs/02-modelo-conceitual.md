# Gradua Aí: modelo conceitual

Data: 09/12/2026, revisado em 14/12/2026 (termos da tela, seção 2.1; vários cursos ativos; passo a passo só cria; rascunho na API, aprovado em 14/12/2026; conta arquivada, 15/12/2026). Status: aprovado em 15/12/2026.
Base: [01-produto.md](01-produto.md). Cobre o produto inteiro (partes A a E). Sem tabelas nem colunas: isso é o modelo lógico.

## 1. Contexto e atores

| Ator | Papel | Conta |
|---|---|---|
| Aluno (`student`) | planeja e acompanha o próprio curso | sim |
| Administrador (`admin`) | opera o catálogo e o calendário acadêmico | sim |
| Superusuário (`superuser`) | o dono do produto: tudo do administrador, mais gerenciar administradores | sim |
| Visitante | usa o planejamento avulso; ao salvar, vira aluno | não |
| Recrutador de estágio, professor (bolsa, monitoria) | leem o plano ou o perfil pelo link | não |

Sistemas externos: `dados-curriculares` (catálogo), SIGAA (histórico), calendário da instituição (datas), Google (login), Resend (e-mails).

## 2. A ideia central

O modelo tem três blocos:

- **Catálogo:** como o curso é (vem do `dados-curriculares`, igual ao Integra). Ninguém edita pelo site.
- **Trajetória do aluno:** o que **aconteceu** (semestres cursados e resultado de cada cadeira). É fato: vale para todos os planos dele.
- **Planejamento:** o que o aluno **pretende** (plano principal e cenários). Cada plano guarda só as escolhas do aluno; os semestres futuros são calculados a partir da trajetória e do catálogo.

Separar o que aconteceu do que se pretende é o que permite o ciclo do semestre: registrar o resultado atualiza a trajetória, e todos os planos se recalculam sozinhos.

### 2.1 Termos da tela

Na tela, o aluno não vê nome de entidade. Cada termo abaixo vale para o site inteiro, sempre com o mesmo sentido.

| Termo na tela | O que é | Vem de | Onde muda |
|---|---|---|---|
| **Seu curso** | instituição, curso, estrutura e semestre de ingresso | `Enrollment` | passo a passo (ao criar); troca de curso no `/app`: trocar, adicionar outro, encerrar (fluxo 5) |
| **Seu histórico** | o que já aconteceu: semestres e cadeiras feitas, com resultado | trajetória (`StudentTerm`, `Attempt`) | passo a passo ("o que você já cursou", ao criar); folha "Seu histórico" no `/app`; registrar o semestre; importar do SIGAA |
| **Suas preferências** | como quer cursar daqui para frente: trilha, carga e limite de cadeiras por semestre | atributos de `Plan` | passo a passo (ao criar); folha "Preferências" no `/app` |
| **Ajustes** | fixar, adiar ou tirar uma cadeira à mão | `PlanAdjustment` | no plano, na própria cadeira |
| **Plano** | os semestres que faltam até a formatura, **calculados** a partir de curso + histórico + preferências + ajustes | cálculo, nunca guardado | não se edita direto: muda quando uma das quatro coisas acima muda |
| **Cenário** ("E se?") | uma cópia das preferências e ajustes para testar outro caminho, sem mexer no plano principal | `Plan` do tipo cenário | simulação; vira o principal se o aluno aceitar |
| **Passo a passo** | as perguntas que montam curso, histórico e preferências de um curso novo (`/app/new`) | — | **só cria**: na primeira vez e em "Adicionar outro curso"; sempre do zero. Depois de salvo, cada parte se edita no `/app`, na sua própria folha |
| **Rascunho** | o curso que o passo a passo vai montando: curso, histórico e preferências, gravados na API a cada passo, ainda sem dono se a pessoa não entrou | `Enrollment` em rascunho, com o seu histórico e o seu `Plan` | passo a passo; vira um curso de verdade em "Salvar meu plano"; abandonado, sai pela tarefa manual do admin |

Regra de texto: "plano" é sempre o resultado calculado. O que o aluno escolhe são **preferências**; o que já fez é **histórico**. Evitar "configuração", "perfil do plano" e "dados do plano".

## 3. Diagrama

```mermaid
erDiagram
  Institution ||--o{ Campus : "tem"
  Campus ||--o{ Course : "oferece"
  Course ||--o{ Curriculum : "tem estruturas"
  Institution ||--o{ CurricularComponent : "catálogo de cadeiras"
  Curriculum ||--o{ CurriculumComponent : "matriz"
  CurricularComponent ||--o{ CurriculumComponent : "aparece em"
  Curriculum ||--o{ Track : "trilhas"
  Track }o--o{ CurricularComponent : "agrupa"
  Institution ||--o{ AcademicTerm : "calendário"

  User }o--o{ Role : "tem"
  Role }o--o{ Privilege : "concede"
  User ||--o{ AuditEntry : "faz (admin)"
  User ||--o| Student : "é (se aluno)"
  Student |o--o{ Enrollment : "cursa (N ativos); rascunho pode não ter dono"
  Enrollment }o--|| Curriculum : "na estrutura"
  Enrollment ||--o{ StudentTerm : "semestres cursados"
  StudentTerm ||--o{ Attempt : "cadeiras cursadas"
  Attempt }o--|| CurricularComponent : "da cadeira"
  Enrollment ||--o{ OfficialTranscript : "históricos importados"

  Enrollment ||--o{ Plan : "principal + cenários"
  Plan ||--o{ PlanAdjustment : "ajustes"
  PlanAdjustment }o--|| CurricularComponent : "da cadeira"
  Plan }o--o| Track : "trilha escolhida"
  Plan ||--o{ ShareLink : "compartilhado por"

  Student ||--o| Profile : "perfil público"
  Profile ||--o{ ProfileActivity : "atividades"
```

## 4. Entidades

### Catálogo (vem do Integra, sem mudança de conceito)

| Entidade | O que é | Exemplo |
|---|---|---|
| `Institution` | a instituição de ensino, dona do catálogo de cadeiras | UFC |
| `Campus` | o espaço físico onde oferece cursos | Campus do Pici |
| `Course` | o curso de graduação | Engenharia de Computação |
| `Curriculum` | a estrutura curricular, com as horas exigidas e o prazo | Eng. Computação 2024.1 |
| `CurricularComponent` | a cadeira do catálogo: **disciplina** ou **atividade** (subtipos) | CK0211 Fundamentos de Programação |
| `CurriculumComponent` | a cadeira dentro de uma estrutura: natureza, semestre sugerido e pré-requisitos | CK0211 obrigatória no 1º semestre |
| `Track` | trilha de interesse de uma estrutura | Engenharia de Software |
| `AcademicTerm` | **novo:** o período letivo da instituição, com início e fim | UFC 2027.1, de 03/03 a 12/07 |

As equivalências continuam como atributo da cadeira (não são entidade). O registro de importações do catálogo (`DataImport` no Integra) continua, mas é controle do sistema, não domínio.

### Pessoas

| Entidade | O que é | Cardinalidade | Exemplo |
|---|---|---|---|
| `User` | a **conta**: e-mail e formas de entrar (senha, Google); **ativa** ou **arquivada** | — | conta de Alex |
| `Role` | o papel: `ROLE_STUDENT`, `ROLE_ADMIN`, `ROLE_SUPERUSER` | N contas ↔ N papéis | `ROLE_ADMIN` |
| `Privilege` | a ação fina que um papel concede | N papéis ↔ N privilégios | `catalog:import` |
| `AuditEntry` | o registro de uma ação de admin ou superuser | 1 conta → N registros | "importou o catálogo v2026.12" |
| `Student` | o **aluno**, ator do domínio: nome, vínculos, trajetória, planos e perfil | 1 conta com `ROLE_STUDENT` → 1 aluno; contas só de admin não têm aluno | Alex Candido |
| `Profile` | a vitrine pública do aluno, desligada até ele ligar | 1 aluno → 0..1 perfil | `/u/alex-candido` |
| `ProfileActivity` | uma atividade mostrada no perfil, escolhida de uma lista | 1 perfil → N atividades | Monitoria de POO, 2025.2 |

Acesso segue o BRZN (modelo do Spring Security): `User → Role → Privilege`, que viram `GrantedAuthority` no login (`hasRole`, `hasAuthority`). Sem permissão direta na conta: tudo passa por um papel. Privilégios iniciais: `ROLE_ADMIN` tem `catalog:import`, `calendar:manage`, `users:read`; `ROLE_SUPERUSER` tem esses mais `users:manage` e `audit:read`; `ROLE_STUDENT` não tem privilégio extra (o aluno só mexe no que é dele, conferido no service). O superuser é criado na instalação, nunca pelo site. Login com Google é uma identidade ligada à conta, como no BRZN.

### Trajetória (o que aconteceu)

| Entidade | O que é | Cardinalidade | Exemplo |
|---|---|---|---|
| `Enrollment` | o vínculo do aluno com um curso, numa estrutura, desde um semestre de ingresso; **rascunho**, **ativo** ou **encerrado** | 1 aluno → N vínculos, vários ativos (segunda graduação, dupla diplomação), um por estrutura; o rascunho pode ainda não ter aluno | Alex em Eng. Computação 2024.1, desde 2024.1 |
| `StudentTerm` | um semestre do aluno: **em curso**, **concluído** ou **trancado** | 1 vínculo → N semestres; identificado pelo código (`2026.2`), com as datas buscadas em `AcademicTerm` quando cadastradas | Alex em 2026.2, concluído |
| `Attempt` | o aluno cursando uma cadeira num semestre, com o resultado: **aprovado**, **reprovado**, **trancado** ou **aproveitado**; para atividade, as horas | 1 semestre → N tentativas | Cálculo II em 2026.2, reprovado |
| `OfficialTranscript` | um histórico do SIGAA importado, com o código de autenticação e se foi conferido | 1 vínculo → N históricos | histórico emitido em 10/01/2027, conferido |

A mesma cadeira pode ter várias tentativas (reprovou em 2026.2, aprovou em 2027.1). O que o aluno já cumpriu é calculado a partir das tentativas aprovadas e aproveitadas, mais as equivalências.

O primeiro acesso ("estou no 5º semestre") vira tentativas aprovadas nos semestres anteriores, criadas de uma vez.

### Rascunho: o curso antes de salvar

Quem cria tudo é a API, desde o primeiro passo. O navegador nunca gera id.

1. Ao escolher o curso no passo a passo (`/app/new`), a API cria um `Enrollment` **em rascunho**, com o seu `Plan`, e devolve o id do plano.
2. Cada passo seguinte grava nesse mesmo rascunho: semestre de ingresso, histórico (`StudentTerm`, `Attempt`) e preferências (`Plan`).
3. Sem conta, o rascunho não tem aluno. Só o navegador que o criou mexe nele, identificado por um cookie seguro; saber o id não basta.
4. Em "Salvar meu plano", a pessoa entra ou cria a conta, e o rascunho ganha o aluno e vira **ativo**. Nada é copiado: é o mesmo vínculo e o mesmo plano.
5. Rascunho abandonado continua no banco, sem dado pessoal, e entra nos números (quantos começam, quantos salvam). O admin apaga os parados há mais de 30 dias por uma tarefa manual.

O estado é do `Enrollment`, não do `Plan`: o rascunho tem curso e histórico, que são trajetória. Um rascunho não aparece em "Meu curso" nem na troca de curso.

### Planejamento (o que se pretende)

| Entidade | O que é | Cardinalidade | Exemplo |
|---|---|---|---|
| `Plan` | as escolhas do aluno para o futuro: trilha, carga e limite de cadeiras por semestre; é o **principal** ou um **cenário** (o cenário lembra de qual plano veio) | 1 vínculo → 1 principal + N cenários | "Plano principal"; "E se eu reprovar Cálculo II" |
| `PlanAdjustment` | um ajuste à mão: **fixar** uma cadeira num semestre, **adiar** ou **tirar do plano** | 1 plano → N ajustes | adiar CK0282 para 2027.2 |
| `ShareLink` | um link só de leitura do plano, com o que mostra (só progresso, ou o plano) e se está ativo | 1 plano → N links | `/s/k7x2p`, só progresso |

Os semestres futuros do plano **não são guardados**: são calculados a cada vez pelo planejador (como no Integra), a partir da trajetória, do catálogo, das escolhas e dos ajustes. Assim o plano nunca fica desatualizado.

Mudar de estrutura ou de curso (fluxo 5) cria um cenário que aponta para a estrutura de destino; se o aluno aceitar, nasce o vínculo novo (ligado ao anterior), o antigo é encerrado e o cenário vira o plano principal.

## 5. O que não é entidade

| Conceito | O que vira |
|---|---|
| Progresso, cadeiras disponíveis, formatura prevista, semestres futuros | cálculo (services), nunca guardado |
| Login com Google | identidade ligada a `User` (detalhe do modelo lógico) |
| Natureza da cadeira (obrigatória/optativa) | atributo de `CurriculumComponent` (depende da estrutura) |
| Equivalências | atributo da cadeira |
| Resultado da cadeira | atributo de `Attempt` |
| Estado do semestre | atributo de `StudentTerm` |
| Principal ou cenário | atributo de `Plan` |
| Login (senha, Google), sessão, e-mails | integração de autenticação e de envio |
| Tarefas do admin (apagar rascunhos abandonados e contas arquivadas há mais de 30 dias) | ação manual por botão no admin, registrada em `AuditEntry`; o produto não tem rotina automática |
| Conta arquivada | atributo de `User` (a data do pedido): excluir a conta a arquiva, sem apagar nada; entrar nos 30 dias permite mantê-la; depois, a tarefa do admin apaga a conta e tudo dela |
| Dono do rascunho sem conta | cookie seguro do navegador; no banco, só um resumo (hash) dele |
| Lembretes do início e fim do semestre | calculados das datas de `AcademicTerm` |
| Cartão em imagem e PDF | gerados na hora a partir do plano e do perfil |
| Disponibilidade no perfil (estágio a partir de..., bolsa) | atributo de `Profile` |

## 6. Pontos para conferir

- `Enrollment` é o nome para "vínculo do aluno com o curso". Em português o SIGAA chama de "vínculo" ou "matrícula no curso".
- `AcademicTerm` é a única entidade nova no catálogo: o calendário que o administrador cadastra.
- Um aluno com vínculo encerrado mantém a trajetória daquele curso: as tentativas aprovadas são aproveitadas no curso novo pelas equivalências.
