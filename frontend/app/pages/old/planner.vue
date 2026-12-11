<script setup lang="ts">
import type { CatalogItem } from '~/types/gradua'

const route = useRoute()
const slug = route.query.course as string | undefined
if (!slug) {
  await navigateTo('/', { redirectCode: 302 })
}
const code = computed(() => (route.query.curriculum as string | undefined) || undefined)
const { fetchCurriculum, fetchPlan } = useCurricula()
const { data: detail, error } = await useAsyncData(() => `curriculum:${slug}:${code.value ?? ''}`, () => fetchCurriculum(slug!, code.value))
if (error.value || !detail.value) {
  throw createError({ statusCode: 404, statusMessage: 'Estrutura curricular não encontrada', fatal: true })
}
const curriculum = computed(() => detail.value!)
const course = computed(() => curriculum.value.course)
useSeoMeta({ title: () => `Plano · ${course.value.name} · Gradua Aí` })

const { student } = useStudentState()
const { options, update, deferTo, addTo, undoTo, undoAllTo } = usePlanOptions()
const { data: plan } = await useAsyncData(
  () => `plan:${slug}:${code.value ?? ''}`,
  () => fetchPlan(slug!, code.value, student.value, options.value),
  { watch: [student, options] },
)

const catalog = computed(() => {
  const track = new Set(curriculum.value.tracks.find(t => t.slug === plan.value?.track)?.components ?? [])
  return new Map<string, CatalogItem>(curriculum.value.components.map(c => [c.code, {
    code: c.code, name: c.name, hours: c.hours, inTrack: track.has(c.code),
    label: c.activity ? c.kind : (c.mandatory ? 'Obrigatória' : 'Optativa'),
  }]))
})

const crumbs = computed(() => courseCrumbs(curriculum.value))
const context = computed(() => curriculumContext(curriculum.value))
const editTo = computed(() => ({ path: `/old/courses/${slug}`, query: withoutCourse(route.query) }))
const summary = computed(() => {
  if (!plan.value) return ''
  const total = plan.value.progress.total
  const track = curriculum.value.tracks.find(t => t.slug === plan.value?.track)
  const terms = count(plan.value.terms.length, 'semestre', 'semestres')
  const graduation = plan.value.graduation
    ? `formatura em ${plan.value.graduation} (${terms})`
    : 'pronto para se formar'

  return [
    `${percent(total.doneHours, total.requiredHours)}% concluído`,
    graduation,
    track ? `trilha ${track.name}` : null,
  ].filter(Boolean).join(' · ')
})
function withoutCourse(query: Record<string, unknown>) {
  const { course: _, ...rest } = query
  return rest as typeof route.query
}
</script>

<template lang="pug">
.gradua-page-plan
  .plan-top
    SiteContainer
      .plan-top-inner
        SiteBreadcrumb(:items="[...crumbs, { label: course.name, to: editTo }, { label: 'Plano' }]")
        .plan-heading
          div
            h1.plan-title {{ course.name }}
            p.plan-facts {{ context }}
            NuxtLink.plan-map-link(:to="{ path: `/old/courses/${slug}/map`, query: withoutCourse(route.query) }") Ver mapa de pré-requisitos
          PlanActions(:edit-to="editTo" :course="course.name" :context="context" :summary="summary")
        CommonSteps(:current="3" :links="[crumbs[2]?.to, editTo, undefined]")
  SiteContainer
    .plan-body(v-if="plan")
      PlanSummary(:plan="plan")
      PlanOptions(:plan="plan" :tracks="curriculum.tracks" @change="update")
      PlanWhatIf(:slug="slug!" :curriculum="code" :plan="plan" :catalog="catalog")
      PlanAdjustments(
        v-if="plan.adjustments.length" :plan="plan" :catalog="catalog" :undo-to="undoTo"
        :undo-all-to="undoAllTo")
      PlanTabs(:plan="plan" :catalog="catalog" :defer-to="deferTo" :add-to="addTo" :edit-to="editTo")
</template>

<style>
.gradua-page-plan {
  .plan-map-link { @apply text-sm font-semibold text-brand hover:underline; }
  .plan-top { @apply border-b border-line bg-white; }
  .plan-top-inner { @apply space-y-5 py-6; }
  .plan-heading { @apply flex flex-wrap items-end justify-between gap-4; }
  .plan-title { @apply font-display text-3xl font-bold tracking-tight; }
  .plan-facts { @apply mt-1 text-sm text-muted-foreground; }
  .plan-body { @apply space-y-6 py-8; }
}
</style>
