<script setup lang="ts">
export type TermResult = 'passed' | 'failed' | 'withdrawn'
export interface ResultCourse { code: string, name: string, hours: number, activity: boolean }

defineProps<{ courses: ResultCourse[] }>()
const results = defineModel<Record<string, TermResult | undefined>>('results', { required: true })
const hours = defineModel<Record<string, number | undefined>>('hours', { default: () => ({}) })

const OPTIONS: { value: TermResult, label: string }[] = [
  { value: 'passed', label: 'Aprovado' },
  { value: 'failed', label: 'Reprovado' },
  { value: 'withdrawn', label: 'Trancado' },
]

// Cópias locais: o v-model do pai só chega no próximo ciclo, e dois cliques seguidos se perderiam.
const picked = ref({ ...results.value })
const typed = ref({ ...hours.value })
watch(results, (v) => { picked.value = { ...v } })
watch(hours, (v) => { typed.value = { ...v } })

function pick(code: string, value: TermResult) {
  picked.value = { ...picked.value, [code]: value }
  results.value = picked.value
}
function setHours(code: string, raw: string | number) {
  const n = Number(raw)
  typed.value = { ...typed.value, [code]: raw === '' || Number.isNaN(n) ? undefined : n }
  hours.value = typed.value
}
</script>

<template lang="pug">
ul.gradua-result-list
  li.result-item(v-for="c in courses" :key="c.code" :data-answered="results[c.code] || undefined")
    .result-text
      span.result-name {{ c.name }}
      span.result-meta {{ c.code }} · {{ c.hours }} h
    .result-options(role="radiogroup" :aria-label="`Resultado de ${c.name}`")
      button.result-option(
        v-for="o in OPTIONS" :key="o.value" type="button" role="radio" :aria-checked="results[c.code] === o.value"
        :class="`is-${o.value}`" @click="pick(c.code, o.value)") {{ o.label }}
    label.result-hours(v-if="c.activity && results[c.code] === 'passed'")
      span Horas cumpridas
      Input(type="number" min="1" inputmode="numeric" :placeholder="String(c.hours)" :model-value="hours[c.code] ?? ''" @update:model-value="v => setHours(c.code, v)")
</template>

<style>
.gradua-result-list {
  @apply flex flex-col gap-2;
  .result-item { @apply flex flex-col gap-3 rounded-xl border p-3; }
  .result-text { @apply flex min-w-0 flex-col; }
  .result-name { @apply text-sm font-medium leading-snug; }
  .result-meta { @apply text-xs text-muted-foreground; }
  .result-options { @apply grid grid-cols-3 gap-1 rounded-lg bg-muted p-1; }
  .result-option {
    @apply rounded-md px-2 py-1.5 text-xs font-medium text-muted-foreground transition-colors hover:text-foreground;
    &[aria-checked="true"] { @apply bg-background text-foreground shadow-sm; }
    &.is-passed[aria-checked="true"] { @apply text-primary; }
    &.is-failed[aria-checked="true"] { @apply text-destructive; }
  }
  .result-hours { @apply flex items-center justify-between gap-3 text-sm text-muted-foreground; input { @apply w-28; } }
}
</style>
