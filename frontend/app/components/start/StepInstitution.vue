<script setup lang="ts">
import { ChevronDown, Search } from '@lucide/vue'
import type { InstitutionSummary } from '~/types/gradua'

const props = defineProps<{ institutions: InstitutionSummary[], selected: string, loading: boolean }>()
const emit = defineEmits<{ select: [slug: string] }>()
const { query, category, uf, categories, states, filtering, matches, shown, more } = useInstitutionChoices(toRef(props, 'institutions'))
const pills = computed(() => [{ value: 'all', label: 'Todas' }, ...categories.value])
const picked = computed(() => props.institutions.find(i => i.slug === props.selected))
// A escolhida fica sempre à vista, mesmo fora das "mais buscadas" ou do filtro.
const list = computed(() => picked.value && !shown.value.includes(picked.value) ? [picked.value, ...shown.value] : shown.value)
</script>

<template lang="pug">
.gradua-start-step
  .start-search
    Search
    input(v-model="query" type="search" placeholder="Sigla, nome ou cidade" aria-label="Buscar universidade" autofocus)
  StartFilters(v-model="category" label="Tipo" :options="pills" :active="uf === 'all' ? 0 : 1" :total="matches.length" @clear="uf = 'all'")
    .filters-field
      Label(for="filter-uf") Estado
      Select(v-model="uf")
        SelectTrigger#filter-uf.w-full
          SelectValue
        SelectContent
          SelectItem(value="all") Todos os estados
          SelectItem(v-for="s in states" :key="s" :value="s") {{ s }}
  p.start-list-label {{ filtering ? `${matches.length} universidades` : 'Mais buscadas' }}
  .start-grid(v-if="loading")
    Skeleton.h-20.rounded-2xl(v-for="n in 6" :key="n")
  .start-grid(v-else role="radiogroup" aria-label="Universidades")
    StartChoiceCard(
      v-for="i in list" :key="i.slug" :title="i.name" :mark="i.acronym" :selected="i.slug === selected"
      :meta="`${i.categoryLabel} · ${i.city}, ${i.state} · ${i.courseCount} cursos`" @click="emit('select', i.slug)")
    Button.start-more.col-span-full(v-if="shown.length < matches.length" variant="outline" @click="more")
      | Ver mais universidades
      ChevronDown(data-icon="inline-end")
  p.start-empty(v-if="!loading && filtering && !matches.length") Nenhuma universidade encontrada. Tente outro nome ou tire os filtros.
</template>
