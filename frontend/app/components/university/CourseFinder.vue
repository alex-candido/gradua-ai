<script setup lang="ts">
import { Search, SlidersHorizontal, X } from '@lucide/vue'
import type { CourseGrouping } from '~/composables/useUniversityPage'

type Option = { value: string, label: string }

const props = defineProps<{
  options: { campuses: Option[], degrees: Option[], shifts: Option[] }
  campusCounts: Record<string, number>
  total: number
  allCount: number
  campusCount: number
  activeFilters: number
  filtering: boolean
}>()
const emit = defineEmits<{ clear: [] }>()
const query = defineModel<string>('query', { required: true })
const campus = defineModel<string>('campus', { required: true })
const degree = defineModel<string>('degree', { required: true })
const shift = defineModel<string>('shift', { required: true })
const grouping = defineModel<CourseGrouping>('grouping', { required: true })

const summary = computed(() => props.filtering
  ? `${props.total} de ${props.allCount} cursos`
  : `${props.allCount} cursos em ${props.campusCount} ${props.campusCount === 1 ? 'campus' : 'campi'}`)
</script>

<template lang="pug">
.gradua-university-course-finder
  .course-finder-head
    div
      h2.course-finder-title Cursos
      p.course-finder-summary(aria-live="polite") {{ summary }}
    Tabs.course-finder-grouping(v-model="grouping")
      TabsList
        TabsTrigger(value="campus") Por campus
        TabsTrigger(value="az") A–Z
  .course-finder-bar
    label.course-finder-search
      Search
      input(v-model="query" type="search" placeholder="Buscar curso" aria-label="Buscar curso")
      button.course-finder-search-clear(v-if="query" type="button" aria-label="Limpar busca" @click="query = ''")
        X
    UniversityCourseFilters.course-finder-inline(
      v-model:campus="campus" v-model:degree="degree" v-model:shift="shift" :options="options" :campus-counts="campusCounts")
    Sheet
      SheetTrigger(as-child)
        Button.course-finder-sheet-trigger(variant="outline")
          SlidersHorizontal
          | Filtrar
          span.course-finder-badge(v-if="activeFilters") {{ activeFilters }}
      SheetContent.gradua-university-course-sheet(side="bottom")
        SheetHeader
          SheetTitle Filtrar cursos
          SheetDescription {{ summary }}
        .course-sheet-body
          UniversityCourseFilters(
            stacked v-model:campus="campus" v-model:degree="degree" v-model:shift="shift" :options="options" :campus-counts="campusCounts")
        SheetFooter.course-sheet-footer
          Button(variant="ghost" :disabled="!activeFilters" @click="emit('clear')") Limpar
          SheetClose(as-child)
            Button Ver {{ total }} {{ total === 1 ? 'curso' : 'cursos' }}
    Button.course-finder-clear(v-if="activeFilters" variant="ghost" @click="emit('clear')") Limpar filtros
</template>

<style>
.gradua-university-course-finder {
  @apply flex flex-col gap-4;
  .course-finder-head { @apply flex items-end justify-between gap-4; }
  .course-finder-title { @apply font-heading text-2xl font-bold tracking-tight; }
  .course-finder-summary { @apply text-sm text-muted-foreground tabular-nums; }
  .course-finder-bar { @apply flex items-center gap-2; }
  .course-finder-search {
    @apply flex h-10 min-w-0 flex-1 items-center gap-2 rounded-xl border bg-card px-3 transition;
    &:focus-within { @apply border-ring ring-4 ring-ring/15; }
    svg { @apply size-4 shrink-0 text-muted-foreground; }
    input { @apply h-full min-w-0 flex-1 bg-transparent text-base outline-none placeholder:text-muted-foreground sm:text-sm; }
    input::-webkit-search-cancel-button { @apply appearance-none; }
  }
  .course-finder-search-clear { @apply grid size-6 place-items-center rounded-md hover:bg-muted; }
  .course-finder-inline { @apply hidden lg:flex; }
  .course-finder-sheet-trigger { @apply h-10 rounded-xl lg:hidden; }
  .course-finder-badge { @apply grid size-5 place-items-center rounded-full bg-primary text-xs text-primary-foreground; }
  .course-finder-clear { @apply hidden h-10 lg:inline-flex; }
}

.gradua-university-course-sheet {
  @apply rounded-t-3xl;
  .course-sheet-body { @apply px-4; }
  .course-sheet-footer { @apply flex-row items-center justify-between; }
}
</style>
