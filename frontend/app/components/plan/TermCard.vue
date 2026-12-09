<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'
import type { CatalogItem, PlanTerm } from '~/types/gradua'

const props = defineProps<{
  term: PlanTerm
  maxHours: number
  catalog: Map<string, CatalogItem>
  deferTo: (code: string) => RouteLocationRaw
  addTo: (code: string) => RouteLocationRaw
}>()
const adding = ref(false)
const addable = computed(() => props.term.addable.map(code => props.catalog.get(code)).filter(c => !!c))
</script>

<template lang="pug">
article.gradua-plan-term-card
  header.term-card-head
    h3.term-card-title {{ term.label }}{{ term.number === 1 ? ' · próximo semestre' : '' }}
    span.term-card-load(
      :class="{ 'is-over': term.hours > maxHours }"
      :title="term.hours > maxHours ? 'Acima da carga que você escolheu' : undefined")
      | {{ hours(term.hours) }} · {{ count(term.components.length, 'cadeira', 'cadeiras') }}
  ul.term-card-list
    li.term-card-item(v-for="c in term.components" :key="c.code")
      span.term-card-name
        span.plan-star(v-if="c.inTrack" title="Da sua trilha") ★
        | {{ c.name }}
      span.term-card-meta {{ c.code }} · {{ kindLabel(c) }} · {{ hours(c.workloadHours) }}
      NuxtLink.term-card-defer(
        :to="deferTo(c.code)" replace title="Tirar deste semestre e refazer o plano") adiar
  .term-card-add(v-if="addable.length")
    button.term-card-add-toggle(
      type="button" :aria-expanded="adding" @click="adding = !adding") {{ adding ? 'fechar' : '+ adicionar cadeira' }}
    ul.term-card-add-list(v-if="adding")
      li(v-for="c in addable" :key="c.code")
        NuxtLink.term-card-add-item(:to="addTo(c.code)" replace @click="adding = false")
          span.term-card-name
            span.plan-star(v-if="c.inTrack" title="Da sua trilha") ★
            | {{ c.name }}
          span.term-card-meta {{ c.code }} · {{ c.label }} · {{ hours(c.hours) }}
</template>

<style>
.gradua-plan-term-card {
  @apply card p-0;
  .term-card-head { @apply flex items-baseline justify-between gap-3 border-b border-line px-5 py-3; }
  .term-card-title { @apply font-semibold; }
  .term-card-load { @apply text-xs text-muted-foreground; }
  .term-card-load.is-over { @apply font-medium text-highlight; }
  .term-card-list { @apply divide-y divide-line/70 px-5; }
  .term-card-item { @apply grid grid-cols-[1fr_auto] items-center gap-x-3 py-2.5 text-sm; }
  .term-card-meta { @apply col-start-1 text-xs text-muted-foreground; }
  .term-card-defer { @apply col-start-2 row-span-2 row-start-1 text-xs font-medium text-muted-foreground hover:text-brand hover:underline; }
  .term-card-add { @apply border-t border-line px-5 py-2.5; }
  .term-card-add-toggle { @apply text-xs font-medium text-brand hover:underline; }
  .term-card-add-list { @apply mt-2 max-h-64 divide-y divide-line/70 overflow-y-auto rounded-lg border border-line; }
  .term-card-add-item { @apply grid gap-0.5 px-3 py-2 text-sm hover:bg-canvas; }
  .plan-star { @apply mr-1 text-highlight; }
}
</style>
