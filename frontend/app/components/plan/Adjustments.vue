<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'
import type { Adjustment, CatalogItem, PlanView } from '~/types/gradua'

const props = defineProps<{
  plan: PlanView
  catalog: Map<string, CatalogItem>
  undoTo: (kind: 'skip' | 'add', value: string) => RouteLocationRaw
  undoAllTo: RouteLocationRaw
}>()

const name = (code: string) => props.catalog.get(code)?.name ?? code

function describe(a: Adjustment) {
  const add = a.kind === 'add'
  if (!a.applied) {
    return add
      ? `não coube em ${a.label}: os pré-requisitos ainda não estão cumpridos antes dele`
      : 'não mudou nada no plano'
  }

  const moved = a.moved
  const parts = [add ? `em ${a.label}` : `fora de ${a.label}`]
  if (moved.length) {
    const names = moved.slice(0, 3).map(name).join(', ')
    const more = moved.length > 3 ? '…' : ''
    parts.push(`${add ? 'mudou' : 'empurrou'} ${moved.length}: ${names}${more}`)
  }
  if (a.graduationWithout && a.graduationWithout !== props.plan.graduation) {
    parts.push(`formatura ${a.graduationWithout} → ${props.plan.graduation}`)
  }
  return parts.join(' · ')
}
</script>

<template lang="pug">
.gradua-plan-adjustments
  span.adjustments-title Seus ajustes
  span.adjustments-chip(
    v-for="a in plan.adjustments" :key="`${a.kind}:${a.code}-${a.term}`"
    :class="{ 'is-ignored': !a.applied }")
    span.adjustments-kind {{ a.kind === 'add' ? '+' : '−' }}
    span #[strong {{ name(a.code) }}] · {{ describe(a) }}
    NuxtLink.adjustments-undo(
      :to="undoTo(a.kind === 'add' ? 'add' : 'skip', `${a.code}-${a.term}`)" replace
      :aria-label="`Desfazer: ${name(a.code)}`" title="Desfazer") ✕
  NuxtLink.adjustments-undo-all(v-if="plan.adjustments.length > 1" :to="undoAllTo" replace) desfazer todos
</template>

<style>
.gradua-plan-adjustments {
  @apply -mt-2 flex flex-wrap items-center gap-2 text-sm;
  .adjustments-title { @apply text-xs font-medium text-muted-foreground; }
  .adjustments-chip { @apply chip gap-1.5 text-xs; }
  .adjustments-chip strong { @apply font-semibold; }
  .adjustments-chip.is-ignored { @apply text-muted-foreground line-through decoration-muted-foreground/50; }
  .adjustments-kind { @apply font-bold text-brand; }
  .adjustments-undo { @apply text-muted-foreground no-underline hover:text-ink; }
  .adjustments-undo-all { @apply text-xs font-medium text-muted-foreground hover:text-brand hover:underline; }
}
</style>
