<script setup lang="ts">
import { ArrowRight } from '@lucide/vue'
import type { CourseCard } from '~/types/gradua'

const props = defineProps<{ course: CourseCard }>()
const others = computed(() => props.course.curricula.filter(c => !c.current))
</script>

<template lang="pug">
article.gradua-institutions-course-card
  NuxtLink.course-card-link(:to="`/old/courses/${course.slug}`")
    span.course-card-name {{ course.name }}
    span.course-card-kind {{ course.degreeLabel }} · {{ course.shiftLabel }}
    span.course-card-profile {{ course.standardSemesters }} semestres · {{ hours(course.totalHours) }}
    span.course-card-action
      span Estrutura {{ course.current.code }}
      ArrowRight.size-4
  details.course-card-others(v-if="others.length")
    summary.course-card-others-toggle Entrou antes? Outras estruturas
    ul.course-card-others-list
      li(v-for="c in others" :key="c.slug")
        NuxtLink.course-card-others-link(:to="{ path: `/old/courses/${course.slug}`, query: { curriculum: c.code } }") Estrutura {{ c.code }}
</template>

<style>
.gradua-institutions-course-card {
  @apply card flex flex-col p-0 transition hover:-translate-y-0.5 hover:border-brand hover:shadow-md;
  .course-card-link { @apply flex flex-1 flex-col gap-1 p-5; }
  .course-card-name { @apply font-display text-lg leading-snug font-bold; }
  .course-card-kind, .course-card-profile { @apply text-sm text-muted-foreground; }
  .course-card-action { @apply mt-auto inline-flex items-center gap-1.5 pt-4 text-sm font-semibold text-brand; }
  .course-card-others { @apply border-t border-line px-5 py-2.5 text-sm; }
  .course-card-others-toggle { @apply cursor-pointer text-muted-foreground hover:text-brand; }
  .course-card-others-list { @apply mt-2 flex flex-wrap gap-2; }
  .course-card-others-link { @apply badge border border-line bg-white text-ink hover:border-brand; }
}
</style>
