<script setup lang="ts">
import { CalendarCheck, Clock, GraduationCap, History, PieChart, RefreshCw, SlidersHorizontal } from '@lucide/vue'

definePageMeta({ layout: false, middleware: 'account' })
useSeoMeta({ title: 'Meu curso · Gradua Aí', robots: 'noindex' })

const { status, detail, firstSteps, showFirstSteps, markSeen, switcherCourses, course, stats, terms, task, showAllDone, hiddenDone, dismissTask, reload } = useCourseHome()
const icons: Record<string, unknown> = { done: PieChart, graduation: GraduationCap, remaining: CalendarCheck, next: Clock }
const {
  selected: adjusting, open: adjustOpen, sheet, terms: adjustTerms, done: adjustDone, current: adjustCurrent, planned: adjustPlanned,
  canDrop, dropped, saving: adjustSaving, error: adjustError, adjustmentOf, save: saveAdjustment, undo: undoAdjustment,
} = useComponentAdjust()
const {
  isScenario, scenarios, graduation: scenarioGraduation, mainGraduation, movedOf, busy: scenarioBusy, error: scenarioError,
  confirm: scenarioConfirm, name: scenarioName, ask: askScenario, select: selectScenario, create: createScenario,
  rename: renameScenario, discard: discardScenario, adopt: adoptScenario,
} = useScenario()
const { dragging, busy: moving, draggable, optionsOf, start: startDrag, end: endDrag, enter: dragOver, drop: dropOn, move: moveTo, dropState, dropNote, draggedHours } = usePlanDrag()
const scenarioDialog = computed({ get: () => !!scenarioConfirm.value, set: (v) => { if (!v) scenarioConfirm.value = null } })
const { resend } = useAuth()
const planStore = usePlanStore()
const sent = ref(false)
const openCourse = (next: string) => navigateTo(`/app/${next}`)
const preferencesOpen = ref(false)
const historyOpen = ref(false)
const enrollOpen = ref(false)
const resultsOpen = ref(false)
const resultsTerm = ref('')
const closeOpen = ref(false)
const closing = ref(false)
const timeline = useTemplateRef<HTMLElement>('timeline')

async function act(kind: string) {
  if (kind === 'email') { await resend().catch(() => {}); sent.value = true }
  else if (kind === 'pace') preferencesOpen.value = true
  else if (kind === 'enroll') enrollOpen.value = true
  else if (kind === 'results') openResults(detail.value?.cycle.pendingTerm ?? '')
}
function openResults(term: string) {
  resultsTerm.value = term
  resultsOpen.value = true
}
async function firstStep(key: string) {
  if (key === 'next') {
    markSeen('next')
    timeline.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
  else if (key === 'track') preferencesOpen.value = true
  else if (key === 'email') { await resend().catch(() => {}); sent.value = true }
}
async function closeCourse() {
  closing.value = true
  try {
    await planStore.closeCurrent()
    closeOpen.value = false
    await navigateTo('/app', { replace: true })
  }
  finally {
    closing.value = false
  }
}
</script>

<template lang="pug">
.gradua-page-app(:class="{ 'is-scenario': isScenario }")
  AppTopBar(:course="course?.name" :institution="course?.institutionAcronym")
    template(#course v-if="detail")
      CourseSwitcher(:courses="switcherCourses" :current-id="detail.id" @select="openCourse" @add="navigateTo('/app/new')" @close="closeOpen = true")
        span.app-top-course-name {{ course?.name ?? detail.courseName }}
        span.app-top-institution {{ detail.institution }}
        span.app-top-scenario(v-if="isScenario") › {{ detail.name }}
  AppScenarioBar(
    v-if="isScenario && detail" :name="detail.name" :graduation="scenarioGraduation" :main-graduation="mainGraduation"
    :busy="scenarioBusy" @rename="askScenario('rename')" @discard="askScenario('discard')" @adopt="askScenario('adopt')")

  main.app-main
    template(v-if="status === 'error'")
      Alert(variant="destructive")
        AlertTitle Não deu para carregar o seu plano
        AlertDescription
          | Tente de novo em instantes.
          Button.mt-3(size="sm" variant="outline" @click="reload")
            RefreshCw(data-icon="inline-start")
            | Tentar de novo

    template(v-else)
      section.app-head
        div
          p.app-kicker {{ course?.institutionAcronym }} · {{ course?.campusName }}
          h1.app-title {{ course?.name ?? 'Meu curso' }}
        .app-head-actions
          AppScenarioMenu(
            v-if="detail" :scenarios="scenarios" :current-id="detail.id" :main-id="detail.mainId" :main-graduation="mainGraduation"
            :busy="scenarioBusy" @select="selectScenario" @create="createScenario")
          Button(v-if="!isScenario" variant="outline" size="sm" @click="historyOpen = true")
            History(data-icon="inline-start")
            | Seu histórico
          Button(variant="outline" size="sm" @click="preferencesOpen = true")
            SlidersHorizontal(data-icon="inline-start")
            | Preferências

      section.app-stats(aria-label="Situação do curso")
        template(v-if="status === 'ready'")
          CourseStat(v-for="s in stats" :key="s.key" :label="s.label" :value="s.value" :hint="s.hint" :highlight="s.highlight")
            template(#icon)
              component(:is="icons[s.key]")
        template(v-else)
          Skeleton.h-28.rounded-2xl(v-for="n in 4" :key="n")

      FirstSteps(v-if="status === 'ready' && showFirstSteps" :steps="firstSteps" @act="firstStep" @dismiss="markSeen('closed')")

      TaskCard(
        v-if="task" :title="sent ? 'E-mail reenviado' : task.title" :text="sent ? 'Confira a sua caixa de entrada (e o spam).' : task.text"
        :action="sent ? undefined : task.action" dismissible @act="act(task.kind)" @dismiss="dismissTask(task.kind)")

      section.app-plan(ref="timeline")
        .app-plan-head
          h2.app-plan-title Seu plano, semestre a semestre
          p.app-plan-hint Do que você já fez até a formatura.
        TermTimeline(v-if="status === 'ready'" :terms="terms" label="Seu plano, semestre a semestre")
          template(#term="{ term }")
            TermColumn(
              :name="term.name" :when="term.when" :hours="term.hours" :count="term.count" :progress="term.cycle?.status"
              :drop="dropState(term)" :drop-hours="term.hours + draggedHours" :drop-note="dropNote(term.name)"
              @dragover="dragOver(term.name, $event)" @drop.prevent="dropOn(term.name)")
              template(v-for="c in term.chips" :key="c.code")
                MovableChip(
                  v-if="term.when === 'future' && draggable(c.code, c.status)" :name="c.name" :targets="optionsOf(c.code, term.name)"
                  :dragging="dragging?.code === c.code" :busy="moving"
                  @dragstart="startDrag(c.code, term.name, $event)" @dragend="endDrag" @move="to => moveTo(c.code, to)")
                  ComponentChip(
                    :name="c.name" :code="c.code" :hours="c.hours" :status="c.status"
                    :adjustment="adjustmentOf(c.code)" :moved="movedOf(c.code)" @click="adjusting = c.code")
                ComponentChip(
                  v-else :name="c.name" :code="c.code" :hours="c.hours" :status="c.status"
                  :adjustment="adjustmentOf(c.code)" :moved="movedOf(c.code)" @click="adjusting = c.code")
              template(v-if="term.cycle?.action && !isScenario")
                Button.app-term-action(v-if="term.cycle.action === 'enroll'" size="sm" variant="outline" @click="enrollOpen = true") Corrigir matrícula
                Button.app-term-action(v-else-if="term.cycle.action === 'results'" size="sm" @click="openResults(term.name)") Contar como foi
                Button.app-term-action(v-else size="sm" variant="outline" @click="openResults(term.name)") Corrigir resultados
              button.app-more(v-if="term.key === 'done' && (hiddenDone || showAllDone)" type="button" @click="showAllDone = !showAllDone")
                | {{ showAllDone ? 'Mostrar menos' : `Ver as outras ${hiddenDone}` }}
        .app-dropped(v-if="status === 'ready' && dropped.length")
          h3.app-dropped-title Fora do plano
          .app-dropped-list
            ComponentChip(
              v-for="c in dropped" :key="c.code" :name="c.name" :code="c.code" status="planned" adjustment="drop"
              @click="adjusting = c.code")
        .app-plan-loading(v-else-if="status !== 'ready'")
          Skeleton.h-80.w-64.shrink-0.rounded-2xl(v-for="n in 3" :key="n")

  ComponentSheet(
    v-if="sheet" v-model:open="adjustOpen" :item="sheet.item" :requires="sheet.requires"
    :suggested="sheet.suggested" :unlocks="sheet.unlocks" @select="code => adjusting = code")
    AdjustmentForm(
      v-if="!adjustDone" :terms="adjustTerms" :planned="adjustPlanned" :current="adjustCurrent"
      :can-drop="canDrop" :saving="adjustSaving" :error="adjustError" @save="saveAdjustment" @undo="undoAdjustment")
    p.app-sheet-done(v-else) Você já fez esta cadeira.
  AppPreferencesSheet(v-model:open="preferencesOpen")
  SettingsModal
  AppHistorySheet(v-model:open="historyOpen")
  AppEnrollmentSheet(v-model:open="enrollOpen")
  AppResultsSheet(v-model:open="resultsOpen" :term="resultsTerm")
  Dialog(v-model:open="scenarioDialog")
    DialogContent
      template(v-if="scenarioConfirm === 'rename'")
        DialogHeader
          DialogTitle Renomear o cenário
          DialogDescription Um nome que lembre o que você está testando, como "E se eu trancar 2027.1".
        form.app-scenario-form(@submit.prevent="renameScenario")
          Input#scenario-name(v-model="scenarioName" maxlength="100" aria-label="Nome do cenário")
          p.app-scenario-error(v-if="scenarioError" role="alert") {{ scenarioError }}
          DialogFooter
            Button(type="button" variant="outline" :disabled="scenarioBusy" @click="scenarioConfirm = null") Cancelar
            Button(type="submit" :disabled="scenarioBusy") {{ scenarioBusy ? 'Salvando…' : 'Salvar' }}
      template(v-else-if="scenarioConfirm === 'discard'")
        DialogHeader
          DialogTitle Descartar "{{ detail?.name }}"?
          DialogDescription O cenário e os ajustes dele somem. O seu plano principal fica como está.
        p.app-scenario-error(v-if="scenarioError" role="alert") {{ scenarioError }}
        DialogFooter
          Button(variant="outline" :disabled="scenarioBusy" @click="scenarioConfirm = null") Cancelar
          Button(variant="destructive" :disabled="scenarioBusy" @click="discardScenario") {{ scenarioBusy ? 'Descartando…' : 'Descartar cenário' }}
      template(v-else-if="scenarioConfirm === 'adopt'")
        DialogHeader
          DialogTitle Adotar "{{ detail?.name }}" como o seu plano?
          DialogDescription
            | O cenário vira o seu plano principal, com formatura em {{ scenarioGraduation }}.
            | O plano de agora não se perde: vira o cenário "Plano anterior", e dá para voltar a ele.
        p.app-scenario-error(v-if="scenarioError" role="alert") {{ scenarioError }}
        DialogFooter
          Button(variant="outline" :disabled="scenarioBusy" @click="scenarioConfirm = null") Cancelar
          Button(:disabled="scenarioBusy" @click="adoptScenario") {{ scenarioBusy ? 'Adotando…' : 'Adotar como principal' }}
  Dialog(v-model:open="closeOpen")
    DialogContent
      DialogHeader
        DialogTitle Encerrar {{ course?.name ?? 'este curso' }}?
        DialogDescription O curso sai da sua lista e o plano deixa de ser calculado. O histórico continua guardado e vai junto quando você baixar os seus dados. Ainda não dá para reabrir.
      DialogFooter
        Button(variant="outline" :disabled="closing" @click="closeOpen = false") Cancelar
        Button(variant="destructive" :disabled="closing" @click="closeCourse") {{ closing ? 'Encerrando…' : 'Encerrar curso' }}
  AppTabBar
  AuthModal
</template>

<style>
.gradua-page-app {
  @apply min-h-dvh bg-background pb-20 sm:pb-10;
  &.is-scenario { @apply bg-secondary/70; }
  .app-top-scenario { @apply truncate text-sm font-semibold text-primary; }
  .app-scenario-form { @apply space-y-3; }
  .app-scenario-error { @apply text-sm text-destructive; }
  .app-head-actions { @apply flex flex-wrap gap-2; }
  .app-main { @apply mx-auto flex max-w-6xl flex-col gap-6 px-4 pt-6 sm:px-6; }
  .app-head { @apply flex flex-wrap items-end justify-between gap-3; }
  .app-kicker { @apply text-xs font-semibold tracking-wide text-muted-foreground uppercase; }
  .app-title { @apply font-heading text-2xl font-bold tracking-tight sm:text-3xl; }
  .app-stats { @apply grid grid-cols-2 gap-3 lg:grid-cols-4; }
  .app-plan { @apply space-y-3; }
  .app-dropped { @apply space-y-2; }
  .app-dropped-title { @apply text-sm font-semibold text-muted-foreground; }
  .app-dropped-list { @apply grid gap-2 sm:grid-cols-2 lg:grid-cols-4; }
  .app-sheet-done { @apply text-sm font-medium text-success; }
  .app-plan-head { @apply flex flex-wrap items-baseline justify-between gap-2; }
  .app-plan-title { @apply font-heading text-lg font-bold; }
  .app-plan-hint { @apply text-sm text-muted-foreground; }
  .app-more { @apply rounded-xl border border-dashed border-success/40 py-2 text-sm font-medium text-success hover:bg-success-soft; }
  .app-term-action { @apply mt-1 w-full; }
  .app-plan-loading { @apply flex gap-3 overflow-hidden; }
}
</style>
