<script setup lang="ts">
import { ArrowUpRight, BookOpen, GraduationCap, Wrench } from '@lucide/vue'
import type { RouteLocationRaw } from 'vue-router'

const props = defineProps<{
  name: string
  degree: string
  degreeLabel: string
  shiftLabel: string
  semesters: number
  totalHours: number
  to: RouteLocationRaw
  campus?: string
}>()
const kind = computed(() => [props.degreeLabel, props.shiftLabel, props.campus].filter(Boolean).join(' · '))
const icon = computed(() => ({ licentiate: BookOpen, technologist: Wrench }[props.degree] ?? GraduationCap))
</script>

<template lang="pug">
NuxtLink.gradua-course-card.group(:to="to")
  span.course-card-icon
    component(:is="icon")
  span.course-card-body
    span.course-card-name {{ name }}
    span.course-card-meta {{ kind }}
    span.course-card-meta {{ semesters }} semestres · {{ hours(totalHours) }}
  ArrowUpRight.course-card-arrow
</template>

<style>
.gradua-course-card {
  @apply relative flex items-start gap-3 rounded-2xl border bg-card p-4 transition outline-none;
  @apply hover:border-primary/40 hover:shadow-md focus-visible:ring-4 focus-visible:ring-ring/20;
  .course-card-icon { @apply grid size-9 shrink-0 place-items-center rounded-xl bg-primary/8 text-primary [&_svg]:size-4.5; }
  .course-card-body { @apply flex min-w-0 flex-1 flex-col gap-0.5 pr-6; }
  .course-card-name { @apply font-heading leading-snug font-semibold text-pretty; }
  .course-card-meta { @apply text-sm text-muted-foreground; }
  .course-card-arrow { @apply absolute top-4 right-4 size-4 text-muted-foreground/60 transition group-hover:translate-x-0.5 group-hover:-translate-y-0.5 group-hover:text-primary; }
}
</style>
