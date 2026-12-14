<script setup lang="ts">
import type { CourseCard } from '~/types/gradua'

defineProps<{ course: CourseCard | undefined, selected: string }>()
const emit = defineEmits<{ select: [code: string] }>()
</script>

<template lang="pug">
.gradua-start-step
  .start-grid(role="radiogroup" aria-label="Estrutura curricular")
    StartChoiceCard(
      v-for="c in course?.curricula ?? []" :key="c.code" :title="`Estrutura ${c.code}`" :selected="c.code === selected"
      :meta="c.current ? `Em vigor · ${course?.totalHours} h · ${course?.standardSemesters} semestres` : 'Anterior'"
      :badge="c.current ? 'Recomendada' : undefined" @click="emit('select', c.code)")
</template>
