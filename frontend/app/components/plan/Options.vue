<script setup lang="ts">
import type { PlanView, TrackView } from '~/types/gradua'

const props = defineProps<{ plan: PlanView, tracks: TrackView[] }>()
const emit = defineEmits<{ change: [name: 'track' | 'hours' | 'courses', value: string] }>()

const hourOptions = computed(() => hourChoices(props.plan.minHoursPerTerm, props.plan.maxHoursAllowed))
function pick(name: 'track' | 'hours' | 'courses') {
  return (event: Event) => emit('change', name, (event.target as HTMLSelectElement).value)
}
</script>

<template lang="pug">
form.gradua-plan-options(@submit.prevent)
  label.options-field(v-if="tracks.length")
    span.options-label Trilha de interesse
    select.options-select(:value="plan.track ?? ''" @change="pick('track')($event)")
      option(value="") Nenhuma
      option(v-for="t in tracks" :key="t.slug" :value="t.slug") {{ t.name }}
  label.options-field
    span.options-label Horas por semestre
    select.options-select(:value="plan.maxHoursPerTerm" @change="pick('hours')($event)")
      option(v-for="h in hourOptions" :key="h" :value="h") até {{ hours(h) }}
  label.options-field
    span.options-label Cadeiras por semestre
    select.options-select(:value="plan.maxComponentsPerTerm ?? ''" @change="pick('courses')($event)")
      option(value="") Sem limite
      option(v-for="n in [3, 4, 5, 6, 7, 8]" :key="n" :value="n") até {{ n }} cadeiras
</template>

<style>
.gradua-plan-options {
  @apply flex flex-wrap items-end gap-3;
  .options-field { @apply flex flex-col gap-1; }
  .options-label { @apply text-xs font-medium text-muted-foreground; }
  .options-select { @apply field h-10 min-w-44; }
}
</style>
