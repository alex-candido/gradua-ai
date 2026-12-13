<script setup lang="ts">
type Option = { value: string, label: string }

const props = defineProps<{ options: { campuses: Option[], degrees: Option[], shifts: Option[] }, campusCounts: Record<string, number>, stacked?: boolean }>()
const campus = defineModel<string>('campus', { required: true })
const degree = defineModel<string>('degree', { required: true })
const shift = defineModel<string>('shift', { required: true })

const filters = computed(() => [
  { key: 'campus', label: 'Campus', all: 'Todos os campi', model: campus, options: props.options.campuses, counts: props.campusCounts },
  { key: 'degree', label: 'Grau', all: 'Todos os graus', model: degree, options: props.options.degrees, counts: null },
  { key: 'shift', label: 'Turno', all: 'Todos os turnos', model: shift, options: props.options.shifts, counts: null },
].filter(f => f.options.length > 1))
</script>

<template lang="pug">
.gradua-university-course-filters(:class="{ 'is-stacked': stacked }")
  .course-filter-field(v-for="f in filters" :key="f.key")
    span.course-filter-label(v-if="stacked") {{ f.label }}
    Select(v-model="f.model.value")
      SelectTrigger.course-filter(:aria-label="f.label")
        SelectValue
      SelectContent
        SelectItem(value="all") {{ f.all }}
        SelectItem(v-for="o in f.options" :key="o.value" :value="o.value" :disabled="f.counts ? !f.counts[o.value] : false") {{ o.label }}
</template>

<style>
.gradua-university-course-filters {
  @apply flex items-center gap-2;
  .course-filter { @apply h-10 w-40 rounded-xl bg-card; }
  .course-filter-label { @apply text-sm font-medium; }
  &.is-stacked {
    @apply flex-col items-stretch gap-4;
    .course-filter-field { @apply flex flex-col gap-1.5; }
    .course-filter { @apply w-full; }
  }
}
</style>
