<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'
import type { Completed } from '~/types/gradua'

const props = defineProps<{ items: Completed[], editTo: RouteLocationRaw }>()

const groups = computed(() => {
  const isActivity = (c: Completed) => c.kind !== 'Disciplina'
  const mandatory = props.items.filter(c => !isActivity(c) && c.mandatory)
  const byTerm = [...groupBy(mandatory, c => c.suggestedTerm ?? 0)]
    .sort(([a], [b]) => a - b)
    .map(([term, items]) => ({ title: `${term}º semestre`, items }))

  return [
    ...byTerm,
    { title: 'Optativas', items: props.items.filter(c => !isActivity(c) && !c.mandatory) },
    { title: 'Atividades', items: props.items.filter(isActivity) },
  ].filter(g => g.items.length)
})
</script>

<template lang="pug">
.gradua-plan-completed
  p.completed-empty(v-if="!items.length") Você ainda não marcou nenhuma cadeira como cursada.
  section.completed-group(v-for="group in groups" :key="group.title")
    h3.completed-title {{ group.title }} #[span.completed-count {{ group.items.length }}]
    ul.completed-list
      li.completed-item(v-for="c in group.items" :key="c.code")
        span.completed-name {{ c.name }} #[span.completed-code {{ c.code }}]
        span.completed-meta
          span.completed-equivalence(v-if="c.byEquivalence" title="Conta por uma cadeira equivalente que você marcou") por equivalência
          template(v-if="c.completedHours < c.workloadHours") {{ hours(c.completedHours) }} de {{ hours(c.workloadHours) }}
          template(v-else) {{ kindLabel(c) }} · {{ hours(c.workloadHours) }}
  NuxtLink.completed-edit(:to="editTo") Editar o que cursei
</template>

<style>
.gradua-plan-completed {
  @apply space-y-4;
  .completed-empty { @apply py-2 text-sm text-muted-foreground; }
  .completed-group { @apply rounded-xl border border-line bg-white; }
  .completed-title { @apply flex items-center gap-2 border-b border-line px-5 py-3 font-semibold; }
  .completed-count { @apply badge bg-success-soft text-success; }
  .completed-list { @apply divide-y divide-line/70 px-5; }
  .completed-item { @apply flex flex-wrap items-center justify-between gap-x-4 gap-y-1 py-2.5 text-sm; }
  .completed-name { @apply font-medium; }
  .completed-code { @apply ml-1 text-xs font-normal text-muted-foreground; }
  .completed-meta { @apply flex items-center gap-2 text-xs text-muted-foreground; }
  .completed-equivalence { @apply badge bg-highlight/10 text-highlight; }
  .completed-edit { @apply inline-block text-sm font-medium text-brand hover:underline; }
}
</style>
