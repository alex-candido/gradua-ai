<script setup lang="ts">
import { ArrowRight, SearchX } from '@lucide/vue'
import type { CampusCourses } from '~/types/gradua'

const PREVIEW = 6
const props = defineProps<{
  campuses: CampusCourses[]
  acronym: string
  filtered: boolean
  hasCourses: boolean
  campus: string
}>()
const emit = defineEmits<{ clear: [], showCampus: [slug: string] }>()
const found = computed(() => props.campuses.reduce((n, c) => n + c.courses.length, 0))
</script>

<template lang="pug">
.gradua-institutions-course-results(aria-live="polite")
  p.course-results-count(v-if="filtered && found") {{ count(found, 'curso encontrado', 'cursos encontrados') }}
  .course-results-empty(v-if="!found")
    SearchX.course-results-empty-icon
    p.course-results-empty-title {{ hasCourses ? 'Nenhum curso com esses filtros' : `Ainda não temos os cursos da ${acronym}` }}
    button.btn-secondary(v-if="filtered" type="button" @click="emit('clear')") Limpar filtros
  section.campus-group(v-for="group in campuses" v-else :key="group.slug")
    header.campus-group-head
      h2.campus-group-title
        span {{ group.name }}
        span.campus-group-meta {{ group.city }}/{{ group.state }} · {{ count(group.courses.length, 'curso', 'cursos') }}
      button.campus-group-more(
        v-if="!campus && group.courses.length > PREVIEW" type="button"
        @click="emit('showCampus', group.slug)")
        span Ver todos ({{ group.courses.length }})
        ArrowRight.size-4
    .campus-group-grid
      InstitutionsCourseCard(
        v-for="course in (campus ? group.courses : group.courses.slice(0, PREVIEW))"
        :key="course.slug" :course="course")
</template>

<style>
.gradua-institutions-course-results {
  @apply mt-8 space-y-8;
  .course-results-count { @apply text-sm text-muted-foreground; }
  .course-results-empty { @apply flex flex-col items-center gap-1 py-10 text-center; }
  .course-results-empty-icon { @apply mb-2 size-8 text-muted-foreground; }
  .course-results-empty-title { @apply font-semibold; }
  .campus-group-head { @apply mb-4 flex flex-wrap items-center justify-between gap-2; }
  .campus-group-title { @apply flex flex-wrap items-baseline gap-x-3 font-display text-lg font-bold; }
  .campus-group-meta { @apply font-sans text-sm font-normal text-muted-foreground; }
  .campus-group-more { @apply inline-flex items-center gap-1 text-sm font-semibold text-brand hover:underline; }
  .campus-group-grid { @apply grid gap-4 sm:grid-cols-2 lg:grid-cols-3; }
}
</style>
