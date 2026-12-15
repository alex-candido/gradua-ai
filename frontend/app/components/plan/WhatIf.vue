<script setup lang="ts">
import type { CatalogItem, PlanView } from '~/types/gradua'

const props = defineProps<{ slug: string, curriculum?: string, plan: PlanView, catalog: Map<string, CatalogItem> }>()
const { fetchPlan } = useCurricula()
const { student } = useStudentState()
const { options, deferTo } = usePlanOptions()

const kind = ref<'lock' | 'fail' | null>(null)
const first = computed(() => props.plan.terms[0])
const choices = computed(() => first.value?.components ?? [])
const code = ref<string>('')
watch(choices, () => { code.value = choices.value[0]?.code ?? '' }, { immediate: true })

const scenario = ref<PlanView | null>(null)
const loading = ref(false)
watch([kind, code, () => props.plan], async () => {
  scenario.value = null
  if (kind.value !== 'fail' || !code.value || !first.value) return
  loading.value = true
  const skip = [...(options.value.skip ?? []), `${code.value}-${first.value.number}`]
  scenario.value = await fetchPlan(props.slug, props.curriculum, student.value, { ...options.value, skip })
  loading.value = false
})

const result = computed(() => {
  const current = { graduation: props.plan.graduation, terms: props.plan.terms.length }
  if (kind.value === 'lock' && current.graduation) {
    return { title: 'E se trancar o próximo semestre', graduation: nextTerm(current.graduation), terms: current.terms + 1, delayed: [] as string[] }
  }
  if (kind.value === 'fail' && scenario.value) {
    return {
      title: `E se não passar em ${props.catalog.get(code.value)?.name ?? code.value}`,
      graduation: scenario.value.graduation,
      terms: scenario.value.terms.length,
      delayed: delayedCodes(props.plan.terms, scenario.value.terms),
    }
  }
  return null
})
const extra = computed(() => (result.value ? result.value.terms - props.plan.terms.length : 0))
const applyTo = computed(() => (first.value && code.value ? deferTo(code.value, first.value.number) : null))
const names = (codes: string[]) => codes.map(c => props.catalog.get(c)?.name ?? c)
</script>

<template lang="pug">
section.gradua-plan-what-if(v-if="plan.graduation && first")
  h2.what-if-title E se…?
  .what-if-options
    label.what-if-option
      input(v-model="kind" type="radio" value="lock")
      | eu trancar o próximo semestre ({{ first.label }})
    label.what-if-option
      input(v-model="kind" type="radio" value="fail")
      | eu reprovar ou não cursar
      select.what-if-select(v-model="code" :disabled="kind !== 'fail'" aria-label="Cadeira")
        option(v-for="c in choices" :key="c.code" :value="c.code") {{ c.name }}
      | em {{ first.label }}
  p.what-if-loading(v-if="loading") Calculando…
  table.what-if-table(v-if="result")
    thead
      tr
        th
        th Plano atual
        th {{ result.title }}
    tbody
      tr
        th Formatura
        td {{ plan.graduation }}
        td
          | {{ result.graduation ?? '—' }}
          span.what-if-diff(v-if="extra > 0")  (+{{ count(extra, 'semestre', 'semestres') }})
          span.what-if-same(v-else)  (sem atraso)
      tr
        th Semestres
        td {{ plan.terms.length }}
        td {{ result.terms }}
      tr(v-if="kind === 'fail'")
        th Atrasa
        td —
        td {{ result.delayed.length ? names(result.delayed).join(', ') : 'nenhuma outra cadeira' }}
  NuxtLink.what-if-apply(v-if="result && kind === 'fail' && applyTo" :to="applyTo") Aplicar ao meu plano
</template>

<style>
.gradua-plan-what-if {
  @apply card space-y-3 px-5 py-4;
  .what-if-title { @apply text-sm font-semibold; }
  .what-if-options { @apply space-y-2 text-sm; }
  .what-if-option { @apply flex flex-wrap items-center gap-2; }
  .what-if-select { @apply field h-8 max-w-full text-sm; }
  .what-if-loading { @apply text-sm text-muted-foreground; }
  .what-if-table { @apply w-full text-left text-sm; }
  .what-if-table th, .what-if-table td { @apply border-t border-line py-2 pr-3 align-top; }
  .what-if-table thead th { @apply border-t-0 text-xs font-semibold text-muted-foreground; }
  .what-if-diff { @apply font-semibold text-blocked; }
  .what-if-same { @apply text-success; }
  .what-if-apply { @apply btn-secondary h-9 px-4 text-sm; }
}
</style>
