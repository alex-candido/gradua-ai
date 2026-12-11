<script setup lang="ts">
import type { CourseCard } from '~/types/gradua'

const props = defineProps<{ course: CourseCard | undefined, selected: string }>()
const emit = defineEmits<{ select: [code: string] }>()
const value = computed({ get: () => props.selected, set: code => code && emit('select', code) })
const label = (c: CourseCard['curricula'][number]) => c.current ? `${c.code} · em vigor` : c.code
</script>

<template lang="pug">
.gradua-start-step
  .curriculum-field
    Label(for="curriculum") Estrutura curricular
    Select(v-model="value")
      SelectTrigger#curriculum.curriculum-select
        SelectValue(placeholder="Escolha a estrutura")
      SelectContent
        SelectItem(v-for="c in course?.curricula ?? []" :key="c.code" :value="c.code") {{ label(c) }}
    p.start-hint(v-if="course") {{ course.totalHours }} h · {{ course.standardSemesters }} semestres
  p.start-hint É a versão do currículo que vale para você. Se não souber, fique com a que está em vigor; ela já vem marcada.
</template>

<style>
.gradua-start-step {
  .curriculum-field { @apply flex max-w-sm flex-col gap-2; }
  .curriculum-select { @apply h-11 w-full; }
}
</style>
