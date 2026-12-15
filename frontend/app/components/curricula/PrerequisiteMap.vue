<script setup lang="ts">
import type { CurriculumItem } from '~/types/gradua'

const props = defineProps<{ items: CurriculumItem[], done: string[], catalog?: boolean }>()
const selected = ref<string | null>(null)
const showCritical = ref(false)

const mandatory = computed(() => props.items.filter(i => i.mandatory && !i.activity && i.suggestedTerm != null))
const columns = computed(() => {
  const terms = [...new Set(mandatory.value.map(i => i.suggestedTerm!))].sort((a, b) => a - b)
  return terms.map(n => ({ term: n, items: mandatory.value.filter(i => i.suggestedTerm === n) }))
})
const counts = computed(() => unlockCounts(mandatory.value))
const critical = computed(() => new Set(showCritical.value ? criticalPath(mandatory.value, props.done) : []))
const related = computed(() => {
  if (!selected.value) return null
  return {
    before: required(mandatory.value, selected.value),
    after: unlocked(mandatory.value, selected.value),
  }
})

function classes(item: CurriculumItem) {
  const r = related.value
  return [
    props.catalog ? 'is-catalog' : `is-${mapState(item, props.done)}`,
    {
      'is-selected': selected.value === item.code,
      'is-before': r?.before.has(item.code),
      'is-after': r?.after.has(item.code),
      'is-faded': r && selected.value !== item.code && !r.before.has(item.code) && !r.after.has(item.code),
      'is-critical': critical.value.has(item.code),
      'is-suggested': item.suggestedPrerequisites.length > 0,
    },
  ]
}

function toggle(code: string) {
  selected.value = selected.value === code ? null : code
}
</script>

<template lang="pug">
.gradua-curricula-prerequisite-map
  .prerequisite-map-bar
    ul.prerequisite-map-legend(v-if="!catalog")
      li.is-done Cursada
      li.is-available Pode cursar
      li.is-blocked Bloqueada
    label.prerequisite-map-critical
      input(v-model="showCritical" type="checkbox")
      | Destacar caminho crítico
      span(v-if="showCritical") ({{ critical.size }} cadeiras em sequência: pelo menos {{ critical.size }} semestres)
  p.prerequisite-map-hint(v-if="!selected") Toque numa cadeira para ver o que ela exige e o que ela libera.
  p.prerequisite-map-hint(v-else)
    | Exige {{ related?.before.size }} · libera {{ related?.after.size }}.
    button.prerequisite-map-clear(type="button" @click="selected = null") Limpar
  .prerequisite-map-grid
    section.prerequisite-map-column(v-for="col in columns" :key="col.term")
      h3.prerequisite-map-term {{ col.term }}º semestre
      button.prerequisite-map-card(
        v-for="item in col.items" :key="item.code" type="button"
        :class="classes(item)" :title="item.code" @click="toggle(item.code)")
        span.prerequisite-map-name {{ item.name }}
        span.prerequisite-map-meta(v-if="counts.get(item.code)") libera {{ counts.get(item.code) }}
</template>

<style>
.gradua-curricula-prerequisite-map {
  @apply space-y-4;
  .prerequisite-map-bar { @apply flex flex-wrap items-center justify-between gap-3; }
  .prerequisite-map-legend { @apply flex gap-4 text-xs text-muted-foreground; }
  .prerequisite-map-legend li { @apply flex items-center gap-1.5 before:size-2.5 before:rounded-full before:content-['']; }
  .prerequisite-map-legend .is-done { @apply before:bg-success; }
  .prerequisite-map-legend .is-available { @apply before:bg-brand; }
  .prerequisite-map-legend .is-blocked { @apply before:bg-blocked; }
  .prerequisite-map-critical { @apply flex items-center gap-2 text-sm; }
  .prerequisite-map-critical span { @apply text-xs text-muted-foreground; }
  .prerequisite-map-hint { @apply text-sm text-muted-foreground; }
  .prerequisite-map-clear { @apply ml-2 font-semibold text-brand hover:underline; }
  .prerequisite-map-grid { @apply flex gap-3 overflow-x-auto pb-3; }
  .prerequisite-map-column { @apply flex w-44 shrink-0 flex-col gap-2; }
  .prerequisite-map-term { @apply text-xs font-semibold uppercase tracking-wide text-muted-foreground; }
  .prerequisite-map-card {
    @apply flex flex-col gap-1 rounded-lg border-2 bg-white px-3 py-2 text-left text-sm transition;
    &.is-done { @apply border-success/50 bg-success-soft; }
    &.is-available { @apply border-brand/50; }
    &.is-blocked { @apply border-line text-muted-foreground; }
    &.is-catalog { @apply border-line; }
    &.is-suggested { @apply border-dashed; }
    &.is-critical { @apply ring-2 ring-highlight; }
    &.is-before { @apply bg-highlight-soft; }
    &.is-after { @apply bg-brand-soft; }
    &.is-selected { @apply border-ink; }
    &.is-faded { @apply opacity-30; }
  }
  .prerequisite-map-name { @apply leading-snug; }
  .prerequisite-map-meta { @apply text-xs text-muted-foreground; }
}
</style>
