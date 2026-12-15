<script setup lang="ts">
import { ArrowRight, SearchX } from '@lucide/vue'
import type { InstitutionSummary } from '~/types/gradua'

const PREVIEW = 4
const props = defineProps<{ items: InstitutionSummary[], q: string, category: string, filtered: boolean }>()
const emit = defineEmits<{ clear: [], showCategory: [category: string] }>()

const groups = computed(() => {
  const byCategory = groupBy(props.items, item => item.category)

  return [...byCategory].map(([category, items]) => ({
    category, title: items[0]!.categoryPlural, total: items.length,
    items: props.category || items.length <= PREVIEW ? items : items.slice(0, PREVIEW),
    more: !props.category && items.length > PREVIEW,
  }))
})
</script>

<template lang="pug">
.gradua-home-institution-results(aria-live="polite")
  p.institution-results-count(v-if="filtered && items.length") {{ count(items.length, 'instituição encontrada', 'instituições encontradas') }}
  .institution-results-empty(v-if="!items.length")
    SearchX.institution-results-empty-icon
    p.institution-results-empty-title {{ q ? `Ainda não temos “${q}” no catálogo` : 'Nenhuma instituição com esses filtros' }}
    p.institution-results-empty-text Confira a grafia, busque pela cidade ou tire algum filtro.
    button.btn-secondary(type="button" @click="emit('clear')") Limpar busca e filtros
  section.institution-group(v-for="group in groups" v-else :key="group.category")
    header.institution-group-head
      h3.institution-group-title
        span {{ group.title }}
        span.institution-group-total {{ group.total }}
      button.institution-group-more(
        v-if="group.more" type="button" @click="emit('showCategory', group.category)")
        span Ver todas ({{ group.total }})
        ArrowRight.size-4
    .institution-group-grid
      HomeInstitutionCard(v-for="item in group.items" :key="item.slug" :item="item")
</template>

<style>
.gradua-home-institution-results {
  @apply mt-8 space-y-10;
  .institution-results-count { @apply text-sm text-muted-foreground; }
  .institution-results-empty { @apply flex flex-col items-center gap-1 py-10 text-center; }
  .institution-results-empty-icon { @apply mb-2 size-8 text-muted-foreground; }
  .institution-results-empty-title { @apply font-semibold; }
  .institution-results-empty-text { @apply mb-4 text-sm text-muted-foreground; }
  .institution-group-head { @apply mb-4 flex items-center justify-between; }
  .institution-group-title { @apply flex items-center gap-2 font-display text-lg font-bold; }
  .institution-group-total { @apply rounded-full bg-brand-soft px-2 py-0.5 font-sans text-xs font-semibold text-brand; }
  .institution-group-more { @apply inline-flex items-center gap-1 text-sm font-semibold text-brand hover:underline; }
  .institution-group-grid { @apply grid gap-4 sm:grid-cols-2 lg:grid-cols-4; }
}
</style>
