<script setup lang="ts">
import { CalendarCheck, Clock, GraduationCap, PieChart, RefreshCw, SlidersHorizontal, Sparkles } from '@lucide/vue'

definePageMeta({ layout: false, middleware: 'account' })
useSeoMeta({ title: 'Meu curso · Gradua Aí', robots: 'noindex' })

const { status, detail, offerBrowserPlan, firstSteps, showFirstSteps, markSeen, switcherCourses, course, stats, terms, task, showAllDone, hiddenDone, dismissTask, reload } = useCourseHome()
const icons: Record<string, unknown> = { done: PieChart, graduation: GraduationCap, remaining: CalendarCheck, next: Clock }
const { resend } = useAuth()
const planStore = usePlanStore()
const importing = ref(false)
const importFailed = ref(false)
async function importPlan() {
  importing.value = true
  importFailed.value = false
  try { await planStore.importBrowserPlan() }
  catch { importFailed.value = true }
  finally { importing.value = false }
}
function startFresh() {
  planStore.dismissBrowserPlan()
  navigateTo('/app/start')
}
const sent = ref(false)
const preferencesOpen = ref(false)
const closeOpen = ref(false)
const closing = ref(false)
const timeline = useTemplateRef<HTMLElement>('timeline')

async function act(kind: string) {
  if (kind === 'email') { await resend().catch(() => {}); sent.value = true }
  else if (kind === 'pace') preferencesOpen.value = true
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
  }
  finally {
    closing.value = false
  }
}
</script>

<template lang="pug">
.gradua-page-app
  AppTopBar(:course="course?.name" :institution="course?.institutionAcronym")
    template(#course v-if="detail")
      CourseSwitcher(:courses="switcherCourses" :current-id="detail.id" @select="planStore.switchTo" @add="navigateTo('/app/start')" @close="closeOpen = true")
        span.app-top-course-name {{ course?.name ?? detail.courseName }}
        span.app-top-institution {{ detail.institution }}

  main.app-main
    template(v-if="offerBrowserPlan")
      section.app-empty
        span.app-empty-icon
          Sparkles
        h1.app-empty-title Encontramos um plano neste navegador
        p.app-empty-text Ele foi montado antes de você ter conta. Trazer para a sua conta? Assim ele fica salvo em qualquer aparelho.
        p.app-empty-error(v-if="importFailed") Não deu para trazer o plano. Tente de novo ou monte um novo.
        .app-empty-actions
          Button(variant="outline" :disabled="importing" @click="startFresh") Montar um novo
          Button(:disabled="importing" @click="importPlan") {{ importing ? 'Trazendo…' : 'Trazer para a conta' }}

    template(v-else-if="status === 'empty'")
      section.app-plan(ref="timeline")-loading

    template(v-else-if="status === 'error'")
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
            TermColumn(:name="term.name" :when="term.when" :hours="term.hours" :count="term.count")
              ComponentChip(v-for="c in term.chips" :key="c.code" :name="c.name" :code="c.code" :hours="c.hours" :status="c.status")
              button.app-more(v-if="term.key === 'done' && (hiddenDone || showAllDone)" type="button" @click="showAllDone = !showAllDone")
                | {{ showAllDone ? 'Mostrar menos' : `Ver as outras ${hiddenDone}` }}
        .app-plan-loading(v-else)
          Skeleton.h-80.w-64.shrink-0.rounded-2xl(v-for="n in 3" :key="n")

  AppPreferencesSheet(v-model:open="preferencesOpen")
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
  .app-main { @apply mx-auto flex max-w-6xl flex-col gap-6 px-4 pt-6 sm:px-6; }
  .app-empty { @apply mt-10 flex flex-col items-center gap-3 rounded-3xl border border-dashed bg-card p-10 text-center; }
  .app-empty-icon { @apply grid size-12 place-items-center rounded-2xl bg-secondary text-primary [&_svg]:size-6; }
  .app-empty-title { @apply font-heading text-xl font-bold; }
  .app-empty-text { @apply mb-2 max-w-sm text-sm text-muted-foreground; }
  .app-empty-error { @apply text-sm text-destructive; }
  .app-empty-actions { @apply flex flex-wrap justify-center gap-2; }
  .app-head { @apply flex flex-wrap items-end justify-between gap-3; }
  .app-kicker { @apply text-xs font-semibold tracking-wide text-muted-foreground uppercase; }
  .app-title { @apply font-heading text-2xl font-bold tracking-tight sm:text-3xl; }
  .app-stats { @apply grid grid-cols-2 gap-3 lg:grid-cols-4; }
  .app-plan { @apply space-y-3; }
  .app-plan-head { @apply flex flex-wrap items-baseline justify-between gap-2; }
  .app-plan-title { @apply font-heading text-lg font-bold; }
  .app-plan-hint { @apply text-sm text-muted-foreground; }
  .app-more { @apply rounded-xl border border-dashed border-success/40 py-2 text-sm font-medium text-success hover:bg-success-soft; }
  .app-plan-loading { @apply flex gap-3 overflow-hidden; }
}
</style>
