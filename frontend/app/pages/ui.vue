<script setup lang="ts">
import { ArrowLeft, ArrowRight, ChevronDown, Download, ChevronLeft, ChevronRight, Plus, RefreshCw, Save, Search, Settings, SlidersHorizontal, Trash2, X } from '@lucide/vue'

definePageMeta({ layout: false, middleware: 'ui-catalog' })
useHead({ title: 'Catálogo de componentes · Gradua Aí', meta: [{ name: 'robots', content: 'noindex' }] })
const sheetOpen = ref(false)
const scenarioBars = [
  { label: 'Formatura mais tarde', name: 'E se eu trancar 2027.1', graduation: '2031.1', main: '2030.2' },
  { label: 'Formatura mais cedo', name: 'Mais carga', graduation: '2030.1', main: '2030.2' },
  { label: 'Mesma formatura', name: 'Cenário 2', graduation: '2030.2', main: '2030.2' },
]
const scenarioList = [
  { id: 's1', name: 'E se eu trancar 2027.1', graduation: '2031.1', createdAt: '2026-12-15T12:00:00Z' },
  { id: 's2', name: 'Mais carga', graduation: '2030.1', createdAt: '2026-12-15T12:00:00Z' },
]
const scenarioFull = Array.from({ length: 5 }, (_, i) => ({ id: `f${i}`, name: `Cenário ${i + 1}`, graduation: '2030.2', createdAt: '2026-12-15T12:00:00Z' }))
const deletePasswordOpen = ref(false)
const deleteWordOpen = ref(false)
const adjustSheetOpen = ref(false)
const adjustTerms = ['2027.1', '2027.2', '2028.1', '2028.2', '2029.1']
const adjustStates = [
  { label: 'Sem ajuste (optativa)', planned: '2027.2', current: null, canDrop: true },
  { label: 'Fixada (obrigatória: sem "Tirar")', planned: '2028.1', current: { kind: 'pin' as const, term: '2028.1', expired: false }, canDrop: false },
  { label: 'Fora do plano', planned: null, current: { kind: 'drop' as const, term: null, expired: false }, canDrop: true },
  { label: 'Ajuste vencido, com erro', planned: '2027.1', current: { kind: 'defer' as const, term: '2026.2', expired: true }, canDrop: true, error: 'Escolha um semestre a partir de 2027.1' },
]
const panelOpen = ref(false)
const panelWideOpen = ref(false)
const enrollOpen = ref(false)
const demoWeek = [
  { code: 'CK0211', name: 'Fundamentos de Programação', teacher: 'Prof. Ana Lima', meetings: [
    { weekday: 1, startsAt: '08:00', endsAt: '10:00', room: 'Bloco 910, sala 3' }, { weekday: 3, startsAt: '08:00', endsAt: '10:00', room: 'Lab 2' }] },
  { code: 'CK0154', name: 'Cálculo Diferencial e Integral I', teacher: null, meetings: [
    { weekday: 2, startsAt: '10:00', endsAt: '12:00', room: null }, { weekday: 4, startsAt: '10:00', endsAt: '12:00', room: null }] },
  { code: 'CK0117', name: 'Matemática Discreta', teacher: null, meetings: [
    { weekday: 1, startsAt: '09:00', endsAt: '11:00', room: 'Bloco 914' }, { weekday: 5, startsAt: '15:30', endsAt: '17:30', room: null }] },
]
const demoRows = ref([{ weekday: 1, startsAt: '08:00', endsAt: '10:00', room: 'Bloco 910' }])
const demoSlots = [1, 2, 3, 4, 5].map(n => ({ shift: 'M', slot: n, startsAt: `${String(7 + n).padStart(2, '0')}:00`, endsAt: `${String(8 + n).padStart(2, '0')}:00` }))
const demoClashes = [{ weekday: 1, startsAt: '09:00', endsAt: '10:00', codes: ['CK0211', 'CK0117'] }]
const demoResultCourses = [
  { code: 'CK0211', name: 'Fundamentos de Programação', hours: 64, activity: false },
  { code: 'CK0154', name: 'Cálculo Diferencial e Integral I', hours: 96, activity: false },
  { code: 'AT0001', name: 'Atividades Complementares', hours: 192, activity: true },
]
const demoResults = ref<Record<string, 'passed' | 'failed' | 'withdrawn' | undefined>>({ CK0211: 'passed', AT0001: 'passed' })
const demoHours = ref<Record<string, number | undefined>>({})
const enrollCourses = [
  { code: 'CK0211', name: 'Fundamentos de Programação', hours: 64 },
  { code: 'CK0154', name: 'Cálculo Diferencial e Integral I', hours: 96 },
  { code: 'CK0117', name: 'Matemática Discreta', hours: 64 },
]
const enrollAvailable = [
  { code: 'CK0222', name: 'Laboratório de Programação', hours: 32 },
  { code: 'CK0245', name: 'Introdução à Computação', hours: 32 },
  { code: 'CK0326', name: 'Álgebra Linear', hours: 64 },
]
const enrollSelected = ref(enrollCourses.map(c => c.code))
const panelHours = ref(384)
const firstSteps = [
  { key: 'next', title: 'Confira o próximo semestre', text: 'Veja se as cadeiras de 2027.1 fazem sentido para você.', done: true },
  { key: 'track', title: 'Escolha a sua trilha', text: 'O plano prioriza as optativas da trilha.', done: false, action: 'Escolher' },
  { key: 'email', title: 'Confirme o seu e-mail', text: 'Sem confirmar, não dá para recuperar a conta.', done: false, action: 'Reenviar' },
]
const switcherCourses = [
  { id: 'a', name: 'Engenharia de Computação', institution: 'UFC', curriculum: '2024.1', percent: 53 },
  { id: 'b', name: 'Matemática Industrial', institution: 'UFC', curriculum: '2019.1', percent: 12 },
]
const { chips, terms, sections, form, authViews, progress, step, steps, rows, notify, notifyError } = useUiCatalog()
const uiFilter = ref('all')
</script>

<template lang="pug">
.gradua-ui-catalog
  header.ui-catalog-header
    .ui-catalog-container.ui-catalog-header-bar
      .ui-catalog-brand
        SiteLogo
        Badge(variant="secondary") Catálogo · camada 1
      nav.ui-catalog-nav(aria-label="Seções")
        a.ui-catalog-nav-link(v-for="s in sections" :key="s.id" :href="`#${s.id}`") {{ s.label }}

  main.ui-catalog-container.ui-catalog-main
    section.ui-catalog-intro
      h1.ui-catalog-title Base de componentes
      p.ui-catalog-lead shadcn-vue (estilo Vega) com a paleta e a tipografia do Gradua Aí. Tudo o que as telas usam sai daqui.

    section#domain.ui-catalog-section
      h2.ui-catalog-section-title Domínio
      p.ui-catalog-lead A cadeira, o semestre, o progresso e a formatura: as peças que só o Gradua Aí tem.
      h3.ui-catalog-sub Cadeira · todos os estados (sempre o mesmo formato)
      .ui-catalog-chips
        ComponentChip(v-for="c in chips" :key="c.name" v-bind="c")
        ComponentChip(name="Cálculo Diferencial e Integral II" status="catalog" code="CB0535" :hours="96" detail="Exige: Cálculo I" @click="sheetOpen = true")
      h3.ui-catalog-sub Cadeira com ajuste (fixada, adiada, fora do plano)
      .ui-catalog-chips
        ComponentChip(name="Engenharia de Software" status="planned" code="CK0235" :hours="64" adjustment="pin")
        ComponentChip(name="Redes de Computadores" status="planned" code="CK0244" :hours="64" adjustment="defer")
        ComponentChip(name="Computação Gráfica" status="planned" code="CK0245" :hours="64" adjustment="drop" @click="adjustSheetOpen = true")
      h3.ui-catalog-sub Ajuste da cadeira · todos os estados (dentro da folha, no /app)
      .ui-catalog-adjust
        .ui-catalog-adjust-item(v-for="a in adjustStates" :key="a.label")
          p.ui-catalog-adjust-label {{ a.label }}
          AdjustmentForm(:terms="adjustTerms" :planned="a.planned" :current="a.current" :can-drop="a.canDrop" :error="a.error ?? ''")
        .ui-catalog-adjust-item
          p.ui-catalog-adjust-label Salvando
          AdjustmentForm(:terms="adjustTerms" planned="2027.2" can-drop saving)
      Button(variant="outline" @click="adjustSheetOpen = true") Abrir a folha da cadeira com o ajuste
      ComponentSheet(
        v-model:open="adjustSheetOpen" :item="{ code: 'CK0245', name: 'Computação Gráfica', hours: 64, badge: 'Optativa' }"
        :requires="[{ code: 'CK0211', name: 'Fundamentos de Programação' }]" :suggested="[]" :unlocks="[]")
        AdjustmentForm(:terms="adjustTerms" planned="2027.2" can-drop)
      h3.ui-catalog-sub E se? · faixa do modo cenário
      .ui-catalog-scenario
        .ui-catalog-scenario-item(v-for="b in scenarioBars" :key="b.label")
          p.ui-catalog-adjust-label {{ b.label }}
          AppScenarioBar(:name="b.name" :graduation="b.graduation" :main-graduation="b.main")
      h3.ui-catalog-sub E se? · menu dos cenários (aberto no principal; cheio com 5)
      .ui-catalog-row
        AppScenarioMenu(:scenarios="scenarioList" current-id="main" main-id="main" main-graduation="2030.2")
        AppScenarioMenu(:scenarios="scenarioFull" current-id="f1" main-id="main" main-graduation="2030.2")
      h3.ui-catalog-sub E se? · cadeira que mudou de semestre no cenário
      .ui-catalog-row
        ComponentChip.max-w-64(name="Sistemas Operacionais" code="CRT0008" :hours="64" status="planned" moved="2027.1")
        ComponentChip.max-w-64(name="Computação Gráfica" code="CK0245" :hours="64" status="planned" moved="fora do plano")
      h3.ui-catalog-sub Folha da cadeira (toque na última cadeira acima, ou aqui)
      Button(variant="outline" @click="sheetOpen = true") Abrir a folha da cadeira
      ComponentSheet(
        v-model:open="sheetOpen" :item="{ code: 'CB0535', name: 'Cálculo Diferencial e Integral II', hours: 96, badge: 'Obrigatória · 2º semestre' }"
        :requires="[{ code: 'CB0534', name: 'Cálculo Diferencial e Integral I' }]" :suggested="[{ code: 'CK0211', name: 'Fundamentos de Programação' }]"
        :unlocks="[{ code: 'CB0536', name: 'Cálculo III' }, { code: 'CK0215', name: 'Probabilidade e Estatística' }]")
      h3.ui-catalog-sub Linha do tempo · a mesma em todas as telas
      TermTimeline(:terms="terms")
        template(#term="{ term }")
          TermColumn(:name="term.name" :when="term.when" :hours="term.hours" :count="term.count" :limit="term.limit")
            ComponentChip(v-for="i in term.items" :key="i.name" :name="i.name" :status="i.status")
      h3.ui-catalog-sub Progresso e formatura
      .ui-catalog-domain-row
        ProgressRing(:value="62")
        ProgressRing(:value="62" size="sm")
        GraduationForecast(term="2028.2" :remaining="4")
        GraduationForecast(term="2029.1" previous="2028.2")
        GraduationForecast(term="2028.1" previous="2028.2")
      h3.ui-catalog-sub Números do curso
      .ui-catalog-stats
        CourseStat(label="Do curso feito" value="53%" hint="1896 de 3600 h")
        CourseStat(label="Formatura prevista" value="2029.1" hint="6º semestre agora (2026.2)" highlight)
        CourseStat(label="Semestres que faltam" value="5" hint="até 384 h por semestre")
      h3.ui-catalog-sub Pendência do momento
      TaskCard(title="Confirme o seu e-mail" text="Mandamos um link para ana@exemplo.com. Sem confirmar, não dá para recuperar a conta." action="Reenviar e-mail" dismissible)
      h3.ui-catalog-sub Primeiros passos (some quando os três estão feitos ou ao fechar)
      FirstSteps(:steps="firstSteps")
      h3.ui-catalog-sub Troca de curso (menu no computador, folha por baixo no celular)
      .ui-catalog-row
        CourseSwitcher(:courses="switcherCourses" current-id="a")
          span.text-sm.font-semibold Engenharia de Computação
      h3.ui-catalog-sub Folha do painel (ao lado no computador, por baixo no celular) e número com − e +
      .ui-catalog-row
        Button(variant="outline" @click="panelOpen = true")
          SlidersHorizontal(data-icon="inline-start")
          | Preferências
        Button(variant="outline" @click="panelWideOpen = true") Folha larga (Seu histórico)
      NumberStepper(v-model="panelHours" :min="256" :max="512" :step="32" unit="horas por semestre" :hint="`~${Math.round(panelHours / 16)} h por semana`" label="Horas por semestre")
      PanelSheet(v-model:open="panelOpen" title="Preferências" description="Como você quer cursar daqui para frente.")
        NumberStepper(v-model="panelHours" :min="256" :max="512" :step="32" unit="horas por semestre" :hint="`~${Math.round(panelHours / 16)} h por semana`" label="Horas por semestre")
        template(#footer)
          Button.w-full Salvar
      PanelSheet(v-model:open="panelWideOpen" wide title="Seu histórico" description="Versão larga, para listas como a das cadeiras feitas.")
        p.text-sm.text-muted-foreground A lista do passo “O que já cursou” entra aqui.
        template(#footer)
          Button.w-full Salvar e refazer o plano
      h3.ui-catalog-sub Ciclo do semestre · lembrete e folha da matrícula
      TaskCard(title="Confirme sua matrícula de 2027.1" text="As aulas começam em 01/03 (data aproximada). Diga em que você se matriculou para o plano seguir dali." action="Confirmar matrícula" dismissible @act="enrollOpen = true")
      PanelSheet(v-model:open="enrollOpen" title="Matrícula de 2027.1" description="Desmarque o que você não pegou e adicione o que faltar.")
        EnrollmentList(v-model="enrollSelected" :courses="enrollCourses" :available="enrollAvailable")
        template(#footer)
          .flex.w-full.flex-col.gap-2
            Button.w-full(:disabled="!enrollSelected.length") Confirmar matrícula
            Button.w-full(variant="ghost") Não vou cursar este semestre
      h3.ui-catalog-sub Ciclo do semestre · "Como foi?" e formatura antes e depois
      ResultList(v-model:results="demoResults" v-model:hours="demoHours" :courses="demoResultCourses")
      .grid.gap-3(class="sm:grid-cols-2")
        GraduationChange(before="2031.1" after="2031.2")
        GraduationChange(before="2031.1" after="2031.1")
      h3.ui-catalog-sub Arrastar entre semestres · cartão com alça e "Mover para…"; colunas aceita, por cima e não aceita
      .grid.gap-3(class="sm:grid-cols-3")
        TermColumn(name="2027.1" :hours="192" :count="3" drop="off" drop-note="Falta Cálculo I antes")
          ComponentChip(name="Estrutura de Dados" code="CK0009" :hours="64" status="planned")
        TermColumn(name="2027.2" :hours="256" :count="4")
          MovableChip(name="Álgebra Linear" :targets="[{ term: '2027.1', blocked: 'Cálculo I' }, { term: '2028.1' }, { term: '2028.2' }]")
            ComponentChip(name="Álgebra Linear" code="CK0326" :hours="64" status="planned")
          MovableChip(name="Cálculo II" :targets="[{ term: '2028.1' }, { term: '2028.2' }]" dragging)
            ComponentChip(name="Cálculo II" code="CK0154" :hours="96" status="planned" adjustment="pin")
        TermColumn(name="2028.1" :hours="128" :count="2" drop="over" :drop-hours="224")
          ComponentChip(name="Grafos" code="CK0201" :hours="64" status="planned")
      h3.ui-catalog-sub Minha semana · grade (computador: régua de horas; celular: dia a dia) e cadeiras sem horário
      WeekGrid(:courses="demoWeek" :clashes="demoClashes" :now="{ weekday: 2, time: '10:40' }" monday="2026-12-14")
      PendingSchedules(:courses="[{ code: 'CK0326', name: 'Álgebra Linear' }]")
      h3.ui-catalog-sub Minha semana · horário de uma cadeira (código do SIGAA preenche as aulas; tente 24M12)
      .max-w-md
        ScheduleInput(v-model="demoRows" :slots="demoSlots" id-prefix="ui-schedule")
      h3.ui-catalog-sub Curso · cartão e grupo de campus (aberto, fechado, carregando)
      CourseGroup(title="Pici" :count="3")
        CourseCard(name="Ciência da Computação" degree="bachelor" degree-label="Bacharelado" shift-label="Integral" :semesters="8" :total-hours="3200" to="/ui")
        CourseCard(name="Matemática" degree="licentiate" degree-label="Licenciatura" shift-label="Noturno" :semesters="9" :total-hours="3270" to="/ui")
        CourseCard(name="Gestão de Políticas Públicas" degree="technologist" degree-label="Tecnólogo" shift-label="Noturno" :semesters="6" :total-hours="1800" campus="Benfica" to="/ui")
      CourseGroup(title="Crateús" :count="6" :open="false")
      .ui-catalog-course-loading
        Skeleton.h-24.rounded-2xl(v-for="n in 3" :key="n")

    section#buttons.ui-catalog-section
      h2.ui-catalog-section-title Botões
      .ui-catalog-row
        Button Começar meu plano
        Button(variant="secondary") Planejar este curso
        Button(variant="outline") Ver o mapa
        Button(variant="ghost") Cancelar
        Button(variant="link") Esqueci a senha
        Button(variant="destructive") Excluir conta
      .ui-catalog-row
        Button(variant="highlight") Baixar o plano
        Button(variant="success") Concluída
        Button(variant="warning") Prazo perto
        Button(variant="outline")
          | Entrar
          ArrowRight(data-icon="inline-end")
        Button(disabled)
          Spinner
          | Aguarde…
      .ui-catalog-row
        Button(size="sm") Pequeno
        Button(size="lg") Grande
        Button(size="icon" aria-label="Configurações")
          Settings
        Button(disabled) Desabilitado
        Button(disabled)
          Spinner
          | Salvando…
        Button
          Plus
          | Adicionar horário

    section#button-cases.ui-catalog-section
      h2.ui-catalog-section-title Botões por caso
      .ui-catalog-cases
        .ui-catalog-case
          p.ui-catalog-case-title Ação principal da página
          p.ui-catalog-case-where Hero, chamada final, card do curso, barra do celular
          Button
            | Começar meu plano
            ArrowRight(data-icon="inline-end")
        .ui-catalog-case
          p.ui-catalog-case-title Ao lado da principal
          p.ui-catalog-case-where "Ver como funciona" no hero
          .ui-catalog-row
            Button Começar meu plano
            Button(variant="secondary")
              | Ver como funciona
              ArrowRight(data-icon="inline-end")
        .ui-catalog-case
          p.ui-catalog-case-title Passo a passo
          p.ui-catalog-case-where Rodapé do /app/new
          .ui-catalog-row
            Button(variant="ghost")
              ArrowLeft(data-icon="inline-start")
              | Voltar
            Button
              | Continuar
              ArrowRight(data-icon="inline-end")
        .ui-catalog-case
          p.ui-catalog-case-title Concluir e salvar
          p.ui-catalog-case-where Salvar meu plano
          Button
            Save(data-icon="inline-start")
            | Salvar meu plano
        .ui-catalog-case
          p.ui-catalog-case-title Tentar de novo
          p.ui-catalog-case-where Telas de erro de carregamento
          Button(variant="outline")
            RefreshCw(data-icon="inline-start")
            | Tentar de novo
        .ui-catalog-case
          p.ui-catalog-case-title Ver mais
          p.ui-catalog-case-where Optativas, universidades no passo a passo
          Button.w-full(variant="outline")
            | Ver mais 12 optativas
            ChevronDown(data-icon="inline-end")
        .ui-catalog-case
          p.ui-catalog-case-title Filtro com contagem
          p.ui-catalog-case-where Filtrar cursos no celular
          Button(variant="outline")
            SlidersHorizontal(data-icon="inline-start")
            | Filtrar
            span.gradua-button-count 2
        .ui-catalog-case
          p.ui-catalog-case-title Limpar e cancelar
          p.ui-catalog-case-where Limpar filtros, Cancelar
          .ui-catalog-row
            Button(variant="ghost") Limpar filtros
            Button(variant="ghost") Cancelar
        .ui-catalog-case
          p.ui-catalog-case-title Ir para página de apoio
          p.ui-catalog-case-where Ver as fontes, Pedir inclusão, Voltar ao início
          Button(variant="link")
            | Ver as fontes
            ArrowRight(data-icon="inline-end")
        .ui-catalog-case
          p.ui-catalog-case-title Só ícone
          p.ui-catalog-case-where Setas da linha do tempo, fechar
          .ui-catalog-row
            Button.rounded-full(variant="outline" size="icon-sm" aria-label="Anteriores")
              ChevronLeft
            Button.rounded-full(variant="outline" size="icon-sm" aria-label="Próximos")
              ChevronRight
            Button(variant="ghost" size="icon" aria-label="Fechar")
              X
        .ui-catalog-case
          p.ui-catalog-case-title Ação que apaga
          p.ui-catalog-case-where Excluir conta, remover plano
          Button(variant="destructive")
            Trash2(data-icon="inline-start")
            | Excluir conta

    section#start.ui-catalog-section
      h2.ui-catalog-section-title Passo a passo
      StartFilters(v-model="uiFilter" label="Campus" :options="[{ value: 'all', label: 'Todos os campi' }, { value: 'pici', label: 'Pici' }, { value: 'crateus', label: 'Crateús' }]" :active="0" :total="12")
        p.text-sm.text-muted-foreground Grau e turno ficam aqui.
      .grid.gap-3(class="sm:grid-cols-2")
        StartChoiceCard(title="Ciência da Computação" meta="Bacharelado · Integral · 8 semestres" selected)
        StartChoiceCard(title="Universidade Federal do Ceará" mark="UFC" meta="Federal · Fortaleza, CE · 121 cursos")
      .grid.grid-cols-3.gap-2(class="sm:grid-cols-6")
        StartChoiceCard(compact title="2024.1" meta="6º semestre" selected)
        StartChoiceCard(compact title="2024.2" meta="5º semestre")
        StartChoiceCard(compact title="até 384 h" meta="~24 h/semana")
        StartChoiceCard(compact title="até 7" meta="passa do limite" disabled)

    section#fields.ui-catalog-section
      h2.ui-catalog-section-title Campos
      .ui-catalog-grid
        Field
          FieldLabel(for="ui-name") Nome
          Input#ui-name(v-model="form.name" placeholder="Seu nome")
          FieldDescription Como vai aparecer no seu perfil.
        Field(data-invalid="true")
          FieldLabel(for="ui-email") E-mail
          Input#ui-email(v-model="form.email" type="email" aria-invalid="true")
          FieldError Já existe uma conta com este e-mail.
        Field
          FieldLabel Campus
          Select(v-model="form.campus")
            SelectTrigger.w-full
              SelectValue(placeholder="Escolha o campus")
            SelectContent
              SelectItem(value="pici") Pici
              SelectItem(value="benfica") Benfica
              SelectItem(value="porangabucu") Porangabuçu
        Field
          FieldLabel(for="ui-search") Busca
          .relative
            Search.ui-catalog-input-icon
            Input#ui-search.pl-9(placeholder="Sua universidade ou curso")

    section#choices.ui-catalog-section
      h2.ui-catalog-section-title Escolhas
      .ui-catalog-grid
        .ui-catalog-stack
          .ui-catalog-inline
            Switch#ui-notify(v-model="form.notify")
            Label(for="ui-notify") Lembrar no início e no fim do semestre
          .ui-catalog-inline
            Checkbox#ui-consent(v-model="form.consent")
            Label(for="ui-consent") Aceito os termos de uso
        RadioGroup(v-model="form.scope")
          .ui-catalog-inline
            RadioGroupItem#ui-scope-progress(value="progress")
            Label(for="ui-scope-progress") Só o progresso
          .ui-catalog-inline
            RadioGroupItem#ui-scope-plan(value="plan")
            Label(for="ui-scope-plan") Progresso e plano semestre a semestre

    section#auth.ui-catalog-section
      h2.ui-catalog-section-title Entrada
      p.ui-catalog-lead As peças da janela de entrar e criar conta. Os botões abaixo abrem cada tela da janela de verdade.
      .ui-catalog-grid
        .ui-catalog-stack
          Label(for="ui-password") Senha, com mostrar e ocultar
          PasswordInput(id="ui-password" v-model="form.password" autocomplete="current-password" placeholder="Sua senha")
          Label(for="ui-new-password") Nova senha, com a força
          PasswordInput(id="ui-new-password" v-model="form.newPassword" autocomplete="new-password" strength placeholder="Mínimo de 8 caracteres")
        .ui-catalog-stack
          AuthGoogleButton
          AuthConsentCheckbox(id="ui-auth-consent" v-model="form.accepted")
        AuthBrandPanel.ui-catalog-brand-panel
      .ui-catalog-row
        Button(v-for="v in authViews" :key="v.label" as-child variant="outline")
          NuxtLink(:to="{ query: v.query }") {{ v.label }}
      AuthModal

    section#feedback.ui-catalog-section
      h2.ui-catalog-section-title Avisos e situação
      .ui-catalog-row
        Badge Atual
        Badge(variant="secondary") Optativa
        Badge(variant="outline") 64 h
        Badge(variant="destructive") Falhou
      .ui-catalog-grid
        Alert
          AlertTitle Pré-requisitos sugeridos
          AlertDescription Este curso não tem PPC publicado; os pré-requisitos foram sugeridos e não são oficiais.
        Alert(variant="destructive")
          AlertTitle Link inválido
          AlertDescription Este link já foi usado ou expirou. Peça um novo.
      .ui-catalog-row
        Button(variant="outline" @click="notify") Aviso de sucesso
        Button(variant="outline" @click="notifyError") Aviso de erro
      .ui-catalog-stack
        Label Progresso do curso: {{ progress }}%
        Progress(:model-value="progress")

    section#overlays.ui-catalog-section
      h2.ui-catalog-section-title Sobreposições
      h3.ui-catalog-sub Configurações → Conta: seus dados e excluir conta
      .ui-catalog-settings-data
        SettingsActionRow(title="Seus dados" text="Baixe tudo o que o Gradua Aí guarda sobre você, num arquivo JSON.")
          Button(variant="outline")
            Download(data-icon="inline-start")
            | Baixar meus dados
        SettingsActionRow(title="Excluir conta" text="A conta sai do ar e é apagada de vez em 30 dias, com os cursos e os planos." danger)
          Button(variant="destructive" @click="deletePasswordOpen = true")
            Trash2(data-icon="inline-start")
            | Excluir conta
      .ui-catalog-row
        Button(variant="outline" @click="deletePasswordOpen = true") Confirmar com a senha
        Button(variant="outline" @click="deleteWordOpen = true") Confirmar com EXCLUIR (só Google)
      SettingsDeleteAccountDialog(v-model:open="deletePasswordOpen" uses-password error="Senha incorreta.")
      SettingsDeleteAccountDialog(v-model:open="deleteWordOpen" :uses-password="false")
      .ui-catalog-row
        Dialog
          DialogTrigger(as-child)
            Button(variant="outline") Modal
          DialogContent
            DialogHeader
              DialogTitle Entrar
              DialogDescription Use seu e-mail e senha ou a conta Google.
            Field
              FieldLabel(for="ui-dialog-email") E-mail
              Input#ui-dialog-email(type="email")
            DialogFooter
              Button Entrar
        Sheet
          SheetTrigger(as-child)
            Button(variant="outline") Folha ao lado
          SheetContent
            SheetHeader
              SheetTitle Cálculo II
              SheetDescription CB0704 · 96 h · 2026.2
        Drawer
          DrawerTrigger(as-child)
            Button(variant="outline") Folha por baixo
          DrawerContent
            DrawerHeader
              DrawerTitle Cálculo II
              DrawerDescription Fixar, adiar ou tirar do plano.
            DrawerFooter
              Button Fixar em 2026.2
              Button(variant="outline") Adiar
        DropdownMenu
          DropdownMenuTrigger(as-child)
            Button(variant="outline")
              | Ana
              ChevronDown
          DropdownMenuContent
            DropdownMenuLabel ana@exemplo.com
            DropdownMenuSeparator
            DropdownMenuItem Configurações
            DropdownMenuItem Admin
            DropdownMenuSeparator
            DropdownMenuItem Sair
        Tooltip
          TooltipTrigger(as-child)
            Button(variant="outline") Dica
          TooltipContent Exige Cálculo I
        Popover
          PopoverTrigger(as-child)
            Button(variant="outline") Popover
          PopoverContent
            p.text-sm Libera: Cálculo III, Física III e Métodos Numéricos.

    section#navigation.ui-catalog-section
      h2.ui-catalog-section-title Navegação
      Breadcrumb
        BreadcrumbList
          BreadcrumbItem
            BreadcrumbLink(href="#") Início
          BreadcrumbSeparator
          BreadcrumbItem
            BreadcrumbLink(href="#") UFC
          BreadcrumbSeparator
          BreadcrumbItem
            BreadcrumbPage Engenharia de Computação
      Tabs(default-value="terms")
        TabsList
          TabsTrigger(value="terms") Semestres
          TabsTrigger(value="map") Mapa de pré-requisitos
          TabsTrigger(value="electives") Optativas e trilhas
        TabsContent(value="terms") Os semestres do curso.
        TabsContent(value="map") O mapa de pré-requisitos.
        TabsContent(value="electives") As optativas e as trilhas.
      Stepper(v-model="step")
        StepperItem.ui-catalog-step(v-for="(title, i) in steps" :key="title" :step="i + 1")
          StepperTrigger
            StepperIndicator {{ i + 1 }}
            StepperTitle {{ title }}
          StepperSeparator.ui-catalog-step-separator(v-if="i < steps.length - 1")
      Accordion(type="single" collapsible)
        AccordionItem(value="free")
          AccordionTrigger O Gradua Aí é gratuito?
          AccordionContent Sim, e os dados do catálogo são abertos.
        AccordionItem(value="data")
          AccordionTrigger De onde vêm os dados?
          AccordionContent Das estruturas curriculares públicas das instituições.
      Command.ui-catalog-command
        CommandInput(placeholder="Sua universidade ou curso")
        CommandList
          CommandEmpty Nada encontrado.
          CommandGroup(heading="Universidades")
            CommandItem(value="ufc") UFC · Universidade Federal do Ceará
          CommandGroup(heading="Cursos")
            CommandItem(value="ec") Engenharia de Computação · UFC
            CommandItem(value="cc") Ciência da Computação · UFC

    section#data.ui-catalog-section
      h2.ui-catalog-section-title Dados
      .ui-catalog-grid
        Card
          CardHeader
            CardTitle Engenharia de Computação
            CardDescription UFC · Pici · Bacharelado · Integral
          CardContent
            p.text-sm 10 semestres · 3.712 h
          CardFooter
            Button(size="sm") Planejar este curso
        .ui-catalog-inline
          Avatar
            AvatarFallback AS
          div
            p.text-sm.font-medium Ana Souza
            p.text-xs.text-muted-foreground Engenharia de Computação
      Table
        TableHeader
          TableRow
            TableHead Código
            TableHead Cadeira
            TableHead Carga
            TableHead Situação
        TableBody
          TableRow(v-for="row in rows" :key="row.code")
            TableCell.font-mono {{ row.code }}
            TableCell {{ row.name }}
            TableCell {{ row.hours }} h
            TableCell
              Badge(variant="outline") {{ row.status }}
      Carousel.ui-catalog-carousel(:opts="{ align: 'start' }")
        CarouselContent
          CarouselItem(class="basis-1/2 md:basis-1/3" v-for="term in ['2026.1', '2026.2', '2027.1', '2027.2', '2028.1']" :key="term")
            Card
              CardHeader
                CardTitle {{ term }}
              CardContent
                p.text-sm.text-muted-foreground 5 cadeiras
        CarouselPrevious
        CarouselNext

    section#loading.ui-catalog-section
      h2.ui-catalog-section-title Carregando
      .ui-catalog-grid
        .ui-catalog-stack
          Skeleton(class="h-6 w-2/3")
          Skeleton.h-4.w-full
          Skeleton(class="h-4 w-5/6")
        .ui-catalog-inline
          Spinner
          span.text-sm.text-muted-foreground Gerando seu plano…
      Separator
      p.ui-catalog-lead Próximo: os componentes de domínio (camada 2) e os blocks escolhidos na curadoria.
</template>

<style>
.ui-catalog-cases { @apply grid gap-3 sm:grid-cols-2 lg:grid-cols-3; }
.ui-catalog-case { @apply flex flex-col items-start gap-3 rounded-xl border bg-card p-4; }
.ui-catalog-case-title { @apply text-sm font-semibold; }
.ui-catalog-case-where { @apply -mt-2 text-xs text-muted-foreground; }
.ui-catalog-stats { @apply grid gap-3 sm:grid-cols-3; }
.ui-catalog-course-loading { @apply grid gap-3 sm:grid-cols-2 lg:grid-cols-3; }
.gradua-ui-catalog {
  @apply min-h-screen bg-background;
  .ui-catalog-container { @apply mx-auto w-full max-w-5xl px-4; }
  .ui-catalog-header { @apply sticky top-0 z-30 border-b bg-card/90 backdrop-blur; }
  .ui-catalog-header-bar { @apply flex flex-wrap items-center justify-between gap-3 py-3; }
  .ui-catalog-brand { @apply flex items-center gap-3; }
  .ui-catalog-nav { @apply flex flex-wrap gap-1 text-sm; }
  .ui-catalog-nav-link { @apply rounded-md px-2 py-1 text-muted-foreground hover:bg-accent hover:text-foreground; }
  .ui-catalog-main { @apply space-y-12 py-10; }
  .ui-catalog-title { @apply font-heading text-3xl font-bold; }
  .ui-catalog-lead { @apply mt-2 text-muted-foreground; }
  .ui-catalog-section { @apply scroll-mt-20 space-y-5; }
  .ui-catalog-section-title { @apply font-heading text-xl font-bold; }
  .ui-catalog-row { @apply flex flex-wrap items-center gap-3; }
  .ui-catalog-grid { @apply grid gap-6 md:grid-cols-2; }
  .ui-catalog-stack { @apply space-y-3; }
  .ui-catalog-brand-panel { @apply min-h-72 rounded-xl; }
  .ui-catalog-inline { @apply flex items-center gap-3; }
  .ui-catalog-input-icon { @apply pointer-events-none absolute top-1/2 left-3 size-4 -translate-y-1/2 text-muted-foreground; }
  .ui-catalog-step { @apply relative flex flex-1 flex-col items-center; }
  .ui-catalog-step-separator { @apply absolute top-4 left-[calc(50%+1.25rem)] right-[calc(-50%+1.25rem)] h-px; }
  .ui-catalog-command { @apply rounded-lg border shadow-sm md:max-w-md; }
  .ui-catalog-carousel { @apply mx-12; }
  .ui-catalog-sub { @apply pt-2 text-sm font-semibold text-muted-foreground; }
  .ui-catalog-chips { @apply grid gap-3 sm:grid-cols-2 lg:grid-cols-3; }
  .ui-catalog-settings-data { @apply max-w-md space-y-4 rounded-xl bg-white p-6; }
  .ui-catalog-adjust { @apply grid gap-4 sm:grid-cols-2 lg:grid-cols-3; }
  .ui-catalog-scenario { @apply space-y-3; }
  .ui-catalog-scenario-item { @apply overflow-hidden rounded-xl; }
  .ui-catalog-adjust-item { @apply rounded-2xl border bg-card p-4; }
  .ui-catalog-adjust-label { @apply mb-3 text-xs font-semibold tracking-wide text-muted-foreground uppercase; }
  .ui-catalog-domain-row { @apply flex flex-wrap items-center gap-6; }
}
</style>
