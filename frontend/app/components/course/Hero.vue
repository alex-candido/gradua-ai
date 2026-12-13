<script setup lang="ts">
import { BookOpen, CalendarRange, Clock, ListChecks, MapPin } from '@lucide/vue'
import type { CurriculumDetail } from '~/types/gradua'

defineProps<{ course: CurriculumDetail['course'], code: string, facts: { key: string, label: string, value: string, hint: string }[] }>()
const icons: Record<string, unknown> = { semesters: CalendarRange, hours: Clock, mandatory: ListChecks, electives: BookOpen }
</script>

<template lang="pug">
section.gradua-course-hero
  SiteBreadcrumb(:items="[{ label: 'Início', to: '/' }, { label: course.institutionAcronym, to: `/institutions/${course.institutionSlug}` }, { label: course.name }]")
  .course-hero-tags
    Badge(variant="outline") {{ course.degree }}
    Badge(variant="outline") {{ course.shift }}
    Badge(variant="secondary") Estrutura {{ code }}
  h1.course-hero-title {{ course.name }}
  p.course-hero-place
    MapPin
    | {{ course.campusName }} · {{ course.campusCity }}, {{ course.campusState }} · {{ course.institutionName }}
  .course-hero-facts
    CourseStat(v-for="f in facts" :key="f.key" :label="f.label" :value="f.value" :hint="f.hint")
      template(#icon)
        component(:is="icons[f.key]")
</template>

<style>
.gradua-course-hero {
  @apply flex flex-col;
  .course-hero-tags { @apply mt-6 flex flex-wrap gap-2; }
  .course-hero-title { @apply mt-3 font-heading text-4xl leading-[1.08] font-bold tracking-tight text-balance sm:text-5xl; }
  .course-hero-place { @apply mt-3 flex items-start gap-1.5 text-muted-foreground text-pretty [&_svg]:mt-1 [&_svg]:size-4 [&_svg]:shrink-0; }
  .course-hero-facts { @apply mt-8 grid grid-cols-2 gap-3 xl:grid-cols-4; }
}
</style>
