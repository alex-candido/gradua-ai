<script setup lang="ts">
import { Search } from '@lucide/vue'
import type { CourseFilters } from '~/composables/useCourseSearch'

type Option = { value: string, label: string }
defineProps<{ filters: CourseFilters, campuses: Option[], shifts: Option[], degrees: Option[] }>()
const emit = defineEmits<{ update: [patch: Partial<CourseFilters>] }>()
const value = (event: Event) => (event.target as HTMLInputElement).value
</script>

<template lang="pug">
form.gradua-institutions-course-search(role="search" @submit.prevent)
  .course-search-row
    .course-search-field
      Search.course-search-icon.size-4
      input.course-search-input(
        :value="filters.q" type="search" placeholder="Buscar curso (ex.: engenharia)"
        aria-label="Buscar curso" autocomplete="off"
        @input="emit('update', { q: value($event) })")
    label
      span.sr-only Turno
      select.course-search-select(:value="filters.shift" @change="emit('update', { shift: value($event) })")
        option(value="") Todos os turnos
        option(v-for="o in shifts" :key="o.value" :value="o.value") {{ o.label }}
    label
      span.sr-only Grau
      select.course-search-select(:value="filters.degree" @change="emit('update', { degree: value($event) })")
        option(value="") Todos os graus
        option(v-for="o in degrees" :key="o.value" :value="o.value") {{ o.label }}
  fieldset.course-search-campuses(v-if="campuses.length > 1")
    legend.sr-only Campus
    label.chip(v-for="o in [{ value: '', label: 'Todos os campi' }, ...campuses]" :key="o.value")
      input.sr-only(
        type="radio" name="campus" :value="o.value" :checked="filters.campus === o.value"
        @change="emit('update', { campus: o.value })")
      span {{ o.label }}
</template>

<style>
.gradua-institutions-course-search {
  @apply space-y-3;
  .course-search-row { @apply flex flex-wrap gap-2; }
  .course-search-field { @apply relative min-w-60 flex-1; }
  .course-search-icon { @apply pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 text-muted-foreground; }
  .course-search-input { @apply field h-10 w-full pl-9; }
  .course-search-select { @apply field h-10; }
  .course-search-campuses { @apply flex flex-wrap gap-2; }
}
</style>
