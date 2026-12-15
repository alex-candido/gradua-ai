<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'
import type { CatalogItem, PlanView } from '~/types/gradua'

const props = defineProps<{
  plan: PlanView
  catalog: Map<string, CatalogItem>
  deferTo: (code: string, term: number) => RouteLocationRaw
  addTo: (code: string, term: number) => RouteLocationRaw
  editTo: RouteLocationRaw
}>()
const tabs = computed(() => [
  { key: 'plan', label: 'Plano' },
  { key: 'available', label: `Pode cursar agora (${props.plan.available.length})` },
  { key: 'blocked', label: `Bloqueadas (${props.plan.blocked.length})` },
  { key: 'completed', label: `Cursadas (${props.plan.completed.length})` },
])
const tab = ref('plan')
</script>

<template lang="pug">
.gradua-plan-tabs
  .tabs-bar(role="tablist")
    button.tabs-button(
      v-for="t in tabs" :key="t.key" type="button" role="tab"
      :class="{ 'is-active': tab === t.key }" @click="tab = t.key") {{ t.label }}
  section(v-if="tab === 'plan'")
    .tabs-terms
      PlanTermCard(
        v-for="term in plan.terms" :key="term.number"
        :term="term" :max-hours="plan.maxHoursPerTerm" :catalog="catalog"
        :defer-to="(code) => deferTo(code, term.number)"
        :add-to="(code) => addTo(code, term.number)")
    .tabs-ongoing(v-if="plan.alongTheWay.length")
      p.tabs-ongoing-title Ao longo do curso
      ul.tabs-ongoing-list
        li.tabs-ongoing-item(v-for="c in plan.alongTheWay" :key="c.code")
          span {{ c.name }} #[span.tabs-ongoing-code {{ c.code }}]
          span.tabs-ongoing-hours {{ hours(c.workloadHours) }}
  ul.tabs-list(v-else-if="tab === 'available'")
    li.tabs-list-item(v-for="c in plan.available" :key="c.code")
      span.tabs-list-name
        span.plan-star(v-if="c.inTrack" title="Da sua trilha") ★
        | {{ c.name }}
      span.tabs-list-meta {{ c.code }} · {{ kindLabel(c) }} · {{ hours(c.workloadHours) }}
  PlanCompleted(v-else-if="tab === 'completed'" :items="plan.completed" :edit-to="editTo")
  ul.tabs-list(v-else)
    li.tabs-list-item.is-blocked(v-for="c in plan.blocked" :key="c.code")
      span.tabs-list-name {{ c.name }} #[span.tabs-list-code {{ c.code }}]
      span.tabs-list-missing Falta: {{ c.missing.join(', ') }}
</template>

<style>
.gradua-plan-tabs {
  .tabs-bar { @apply mb-5 flex gap-1 overflow-x-auto border-b border-line; }
  .tabs-button { @apply shrink-0 border-b-2 border-transparent px-4 py-2.5 text-sm font-medium text-muted-foreground hover:text-ink; }
  .tabs-button.is-active { @apply border-brand text-ink; }
  .tabs-terms { @apply grid gap-4 md:grid-cols-2; }
  .tabs-ongoing { @apply card mt-4; }
  .tabs-ongoing-title { @apply font-semibold; }
  .tabs-ongoing-list { @apply mt-2 divide-y divide-line text-sm; }
  .tabs-ongoing-item { @apply flex justify-between gap-3 py-2; }
  .tabs-ongoing-code { @apply ml-1 text-xs text-muted-foreground; }
  .tabs-ongoing-hours { @apply text-muted-foreground; }
  .tabs-list { @apply divide-y divide-line rounded-xl border border-line bg-white; }
  .tabs-list-item { @apply flex flex-wrap items-center justify-between gap-x-4 gap-y-1 px-5 py-3 text-sm; }
  .tabs-list-name { @apply font-medium; }
  .tabs-list-meta { @apply text-xs text-muted-foreground; }
  .tabs-list-item.is-blocked .tabs-list-name { @apply text-muted-foreground; }
  .tabs-list-code { @apply ml-1 text-xs font-normal text-muted-foreground; }
  .tabs-list-missing { @apply badge bg-blocked-soft text-muted-foreground; }
  .plan-star { @apply mr-1 text-highlight; }
}
</style>
