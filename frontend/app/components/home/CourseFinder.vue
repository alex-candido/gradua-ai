<script setup lang="ts">
import { refDebounced } from '@vueuse/core'

interface CourseSummary { slug: string, name: string, institutionAcronym: string, campusName: string }

const q = ref('')
const query = refDebounced(q, 250)
const { data: courses } = await useAsyncData('course-finder', () => $fetch<CourseSummary[]>('/api/v1/courses', {
  query: { q: query.value || undefined },
}), { watch: [query], default: () => [] })
</script>

<template lang="pug">
.gradua-home-course-finder
  input.course-finder-input(v-model="q" type="search" placeholder="Ex.: engenharia de computação" aria-label="Buscar curso")
  ul.course-finder-list
    li(v-for="c in courses" :key="c.slug")
      NuxtLink.course-finder-link(:to="`/courses/${c.slug}`")
        span.course-finder-name {{ c.name }}
        span.course-finder-place {{ c.institutionAcronym }} · {{ c.campusName }}
  p.course-finder-more
    | Prefere navegar?
    NuxtLink(to="/institutions")  Veja as instituições
</template>

<style>
.gradua-home-course-finder {
  @apply space-y-3;
  .course-finder-input { @apply w-full rounded-lg border border-line bg-white px-4 py-3 text-base; }
  .course-finder-list { @apply divide-y divide-line rounded-lg border border-line bg-white; }
  .course-finder-link { @apply flex flex-col px-4 py-3 hover:bg-brand/5 sm:flex-row sm:items-baseline sm:justify-between; }
  .course-finder-name { @apply font-medium text-ink; }
  .course-finder-place { @apply text-sm text-muted-foreground; }
  .course-finder-more { @apply text-sm text-muted-foreground; a { @apply text-brand underline; } }
}
</style>
