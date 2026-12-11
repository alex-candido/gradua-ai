<script setup lang="ts">
import type { CurriculumDetail } from '~/types/gradua'

const props = defineProps<{ detail: CurriculumDetail }>()
const others = computed(() => props.detail.curricula.filter(c => c.slug !== props.detail.slug))
const facts = computed(() => {
  const { course, standardSemesters, limits } = props.detail
  return [course.institutionAcronym, course.campusName, course.degree, course.shift,
    `${standardSemesters} semestres`, hours(limits.totalMinHours)].join(' · ')
})
</script>

<template lang="pug">
header.gradua-curricula-course-facts
  div
    h1.course-facts-name {{ detail.course.name }}
    p.course-facts-line {{ facts }}
  details.course-facts-curricula(v-if="others.length")
    summary.course-facts-curricula-toggle
      span Estrutura {{ detail.code }}
      span.course-facts-curricula-hint (trocar)
    ul.course-facts-curricula-list
      li(v-for="c in others" :key="c.slug")
        NuxtLink.course-facts-curricula-link(:to="{ path: `/old/courses/${detail.course.slug}`, query: { curriculum: c.code } }") Estrutura {{ c.code }}
  span.course-facts-curricula-only(v-else) Estrutura {{ detail.code }}
</template>

<style>
.gradua-curricula-course-facts {
  @apply mt-4 flex flex-wrap items-end justify-between gap-3;
  .course-facts-name { @apply font-display text-3xl font-bold tracking-tight; }
  .course-facts-line { @apply mt-1 text-sm text-muted-foreground; }
  .course-facts-curricula { @apply relative text-sm; }
  .course-facts-curricula-toggle { @apply btn-secondary cursor-pointer list-none gap-1.5; }
  .course-facts-curricula-hint { @apply font-normal text-muted-foreground; }
  .course-facts-curricula-list { @apply absolute right-0 z-10 mt-1 min-w-40 rounded-lg border border-line bg-white p-1 shadow-md; }
  .course-facts-curricula-link { @apply block rounded-md px-3 py-2 hover:bg-canvas; }
  .course-facts-curricula-only { @apply text-sm text-muted-foreground; }
}
</style>
