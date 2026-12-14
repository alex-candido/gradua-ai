<script setup lang="ts">
import { CalendarCheck, Clock, GraduationCap, PieChart, RefreshCw, Sparkles } from '@lucide/vue'

definePageMeta({ layout: false, middleware: 'account' })
useSeoMeta({ title: 'Meu curso · Gradua Aí', robots: 'noindex' })

const { status, detail, offerBrowserPlan, course, stats, terms, task, showAllDone, hiddenDone, dismissTask, reload } = useCourseHome()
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
async function act(kind: string) {
  if (kind === 'email') { await resend().catch(() => {}); sent.value = true }
  else await navigateTo('/app/start')
}
</script>

<template lang="pug">
.gradua-page-app
  AppTopBar(:course="course?.name" :institution="course?.institutionAcronym")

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
      section.app-plan-loading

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
        Button(variant="outline" size="sm" as-child)
          NuxtLink(:to="detail ? `/app/start/${detail.id}/completed` : '/app/start'") Ajustar respostas

      section.app-stats(aria-label="Situação do curso")
        template(v-if="status === 'ready'")
          CourseStat(v-for="s in stats" :key="s.key" :label="s.label" :value="s.value" :hint="s.hint" :highlight="s.highlight")
            template(#icon)
              component(:is="icons[s.key]")
        template(v-else)
          Skeleton.h-28.rounded-2xl(v-for="n in 4" :key="n")

      TaskCard(
        v-if="task" :title="sent ? 'E-mail reenviado' : task.title" :text="sent ? 'Confira a sua caixa de entrada (e o spam).' : task.text"
        :action="sent ? undefined : task.action" dismissible @act="act(task.kind)" @dismiss="dismissTask(task.kind)")

      section.app-plan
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
