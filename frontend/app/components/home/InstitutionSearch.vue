<script setup lang="ts">
import { Search } from '@lucide/vue'
import type { InstitutionFilters } from '~/composables/useInstitutionSearch'

defineProps<{ filters: InstitutionFilters, states: string[] }>()
const emit = defineEmits<{ update: [patch: Partial<InstitutionFilters>] }>()
const value = (event: Event) => (event.target as HTMLInputElement).value

const categories = [
  { value: '', label: 'Todas' },
  { value: 'federal', label: 'Federais' },
  { value: 'state', label: 'Estaduais' },
  { value: 'municipal', label: 'Municipais' },
  { value: 'private', label: 'Particulares' },
]
</script>

<template lang="pug">
form.gradua-home-institution-search(role="search" @submit.prevent)
  .institution-search-field
    Search.institution-search-icon
    input.institution-search-input(
      :value="filters.q" type="search"
      placeholder="Sigla, nome ou cidade (ex.: UFC, Fortaleza)"
      aria-label="Buscar instituição" autocomplete="off"
      @input="emit('update', { q: value($event) })")
  .institution-search-filters
    fieldset.institution-search-categories
      legend.sr-only Categoria administrativa
      label.chip(v-for="option in categories" :key="option.value")
        input.sr-only(
          type="radio" name="category" :value="option.value"
          :checked="filters.category === option.value"
          @change="emit('update', { category: option.value })")
        span {{ option.label }}
    label.institution-search-uf
      span.sr-only Estado
      select(:value="filters.uf" @change="emit('update', { uf: value($event) })")
        option(value="") Todos os estados
        option(v-for="state in states" :key="state" :value="state") {{ state }}
</template>

<style>
.gradua-home-institution-search {
  @apply space-y-4;
  .institution-search-field { @apply relative flex gap-2; }
  .institution-search-icon { @apply pointer-events-none absolute top-1/2 left-3.5 size-5 -translate-y-1/2 text-muted-foreground; }
  .institution-search-input { @apply field h-12 w-full pr-4 pl-11 text-base placeholder:text-muted-foreground/70; }
  .institution-search-filters { @apply flex flex-wrap items-center justify-between gap-3; }
  .institution-search-categories { @apply flex flex-wrap gap-2; }
  .institution-search-uf select { @apply field h-9; }
}
</style>
