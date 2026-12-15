<script setup lang="ts">
import { CalendarDays, ClipboardPaste, Download, Plus, RefreshCw, TriangleAlert } from '@lucide/vue'

definePageMeta({ layout: false, middleware: 'account' })
useSeoMeta({ title: 'Minha semana · Gradua Aí', robots: 'noindex' })

const { id, week, status, pending, hasMeetings, now, monday, clashText, reload } = useWeek()
const { switcherCourses, course, detail } = useCourseHome()
const enrollOpen = ref(false)
const openCourse = (next: string) => navigateTo(`/app/${next}/week`)
const dates = computed(() => week.value ? `${dayMonth(week.value.startsOn)} a ${dayMonth(week.value.endsOn)}${week.value.approximate ? ' (datas aproximadas)' : ''}` : '')

function dayMonth(iso: string) {
  const [, month, day] = iso.split('-')
  return `${day}/${month}`
}
const scheduleOpen = ref(false)
const scheduleCode = ref<string | null>(null)
const pasteOpen = ref(false)
function openSchedule(code: string) {
  scheduleCode.value = code
  scheduleOpen.value = true
}
const calendarUrl = computed(() => `/api/v1/me/plans/${id.value}/week.ics`)
</script>

<template lang="pug">
.gradua-page-week
  AppTopBar(:course="course?.name" :institution="course?.institutionAcronym")
    template(#course v-if="detail")
      CourseSwitcher(:courses="switcherCourses" :current-id="detail.id" @select="openCourse" @add="navigateTo('/app/new')")
        span.app-top-course-name {{ course?.name ?? detail.courseName }}
        span.app-top-institution {{ detail.institution }}

  main.week-main
    template(v-if="status === 'error'")
      Alert(variant="destructive")
        AlertTitle Não deu para carregar a sua semana
        AlertDescription
          | Tente de novo em instantes.
          Button.mt-3(size="sm" variant="outline" @click="reload")
            RefreshCw(data-icon="inline-start")
            | Tentar de novo

    template(v-else-if="status === 'loading' || !week")
      Skeleton.h-10.w-64.rounded-xl
      Skeleton.h-96.rounded-2xl

    template(v-else)
      section.week-head
        div
          p.week-kicker {{ week.mode === 'preview' ? 'Próximo semestre' : 'Semestre' }} · {{ dates }}
          h1.week-title Minha semana · {{ week.term }}
        .week-actions(v-if="week.mode === 'week'")
          Button(variant="outline" size="sm" @click="pasteOpen = true")
            ClipboardPaste(data-icon="inline-start")
            | Colar a lista
          Button(v-if="hasMeetings" as="a" :href="calendarUrl" download variant="outline" size="sm")
            Download(data-icon="inline-start")
            | Exportar para a agenda

      TaskCard(
        v-if="week.mode === 'enroll'" :title="`Confirme sua matrícula de ${week.term}`"
        text="Diga em que você se matriculou para montar a sua semana de aulas." action="Confirmar matrícula" @act="enrollOpen = true")

      template(v-else-if="week.mode === 'preview'")
        Alert
          CalendarDays
          AlertTitle Fora do período de aulas
          AlertDescription Quando {{ week.term }} começar e você confirmar a matrícula, a grade aparece aqui. Estas são as cadeiras que o plano pôs nele.
        ul.week-preview
          li(v-for="c in week.courses" :key="c.code")
            ComponentChip(:name="c.name" :code="c.code" :hours="c.hours" status="planned")

      template(v-else)
        Alert(v-if="clashText.length" variant="destructive")
          TriangleAlert
          AlertTitle Choque de horário
          AlertDescription
            p(v-for="t in clashText" :key="t") {{ t }}.
        .week-empty(v-if="!hasMeetings")
          CalendarDays.week-empty-icon(aria-hidden="true")
          p.week-empty-title Sua semana ainda está vazia
          p.week-empty-text Ponha o horário de cada cadeira, à mão ou colando o código do SIGAA (como 24M12).
          .week-empty-actions
            Button(v-if="pending[0]" size="sm" @click="openSchedule(pending[0].code)")
              Plus(data-icon="inline-start")
              | Adicionar horários
            Button(size="sm" variant="outline" @click="pasteOpen = true")
              ClipboardPaste(data-icon="inline-start")
              | Colar do SIGAA
        WeekGrid(v-else :courses="week.courses" :clashes="week.clashes" :now="now" :monday="monday" @select="openSchedule")
        PendingSchedules(v-if="pending.length" :courses="pending" @add="openSchedule")

  AppTabBar
  AppEnrollmentSheet(v-model:open="enrollOpen")
  AppScheduleSheet(v-model:open="scheduleOpen" :code="scheduleCode" :week="week" @saved="reload")
  AppSchedulePasteSheet(v-model:open="pasteOpen" :week="week" @saved="reload")
</template>

<style>
.gradua-page-week {
  @apply min-h-dvh bg-muted/30 pb-24 md:pb-10;
  .week-main { @apply mx-auto flex max-w-6xl flex-col gap-5 px-4 pt-6 md:px-6; }
  .week-head { @apply flex flex-wrap items-end justify-between gap-3; }
  .week-actions { @apply flex flex-wrap gap-2; }
  .week-empty-actions { @apply mt-3 flex flex-wrap justify-center gap-2; }
  .week-kicker { @apply text-xs font-medium uppercase tracking-wide text-muted-foreground; }
  .week-title { @apply font-heading text-2xl font-bold md:text-3xl; }
  .week-preview { @apply grid gap-2 sm:grid-cols-2 lg:grid-cols-3; }
  .week-empty { @apply flex flex-col items-center gap-2 rounded-2xl border bg-card px-6 py-12 text-center; }
  .week-empty-icon { @apply size-10 text-muted-foreground; }
  .week-empty-title { @apply font-semibold; }
  .week-empty-text { @apply max-w-sm text-sm text-muted-foreground; }
}
</style>
