<script setup lang="ts">
import type { PlanView } from '~/types/gradua'

const props = defineProps<{ plan: PlanView }>()
const total = computed(() => ({
  done: props.plan.progress.total.doneHours,
  required: props.plan.progress.total.requiredHours,
}))
const counted = computed(() => Math.min(total.value.done, total.value.required))
const pct = computed(() => percent(total.value.done, total.value.required))
const terms = computed(() => props.plan.terms)
const first = computed(() => terms.value[0]?.label)
const warning = computed(() => {
  const { unplanned, missingElectiveHours, terms } = props.plan
  if (unplanned.length) {
    const names = unplanned.map(c => c.name).join(', ')
    return `O plano não fecha: ${names} não pôde entrar (falta pré-requisito ou não coube).`
  }
  if (missingElectiveHours > 0) {
    return `Faltaram ${hours(missingElectiveHours)} de optativas que não couberam no plano.`
  }
  if (terms.length >= 20) return 'O plano passou de 20 semestres; aumente a carga por semestre.'
  return null
})
</script>

<template lang="pug">
section.gradua-plan-summary
  div
    p.summary-remaining Faltam {{ hours(total.required - counted) }}
    .summary-track
      .summary-fill(:style="{ width: `${pct}%` }")
    p.summary-total {{ hours(counted) }} de {{ hours(total.required) }} ({{ pct }}%)
  .summary-graduation
    template(v-if="plan.graduation")
      p.summary-graduation-title Formatura prevista: {{ plan.graduation }} ({{ count(terms.length, 'semestre', 'semestres') }})
      p.summary-graduation-date Contando a partir de {{ first }}, o próximo semestre.
    p.summary-graduation-title(v-else) Você já cumpriu tudo
  p.summary-warning(v-if="warning") {{ warning }}
</template>

<style>
.gradua-plan-summary {
  @apply card grid gap-5 sm:grid-cols-[1fr_auto] sm:items-center;
  .summary-remaining { @apply font-display text-3xl font-bold text-brand; }
  .summary-track { @apply mt-3 h-2.5 overflow-hidden rounded-full bg-brand-soft; }
  .summary-fill { @apply h-full rounded-full bg-success transition-all; }
  .summary-total { @apply mt-1.5 text-sm text-muted-foreground; }
  .summary-graduation { @apply rounded-lg bg-canvas px-4 py-3 sm:text-right; }
  .summary-graduation-title { @apply font-semibold; }
  .summary-graduation-date { @apply text-sm text-muted-foreground; }
  .summary-warning { @apply rounded-lg bg-highlight-soft px-4 py-3 text-sm sm:col-span-2; }
}
</style>
