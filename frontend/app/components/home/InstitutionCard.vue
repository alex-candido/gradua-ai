<script setup lang="ts">
import { BookOpen, MapPin } from '@lucide/vue'
import type { InstitutionSummary } from '~/types/gradua'

defineProps<{ item: InstitutionSummary }>()
</script>

<template lang="pug">
NuxtLink.gradua-home-institution-card(:to="`/old/institutions/${item.slug}`")
  .institution-card-head
    span.institution-card-acronym {{ item.acronym }}
    span.badge.institution-card-category {{ item.categoryLabel }}
  p.institution-card-name {{ item.name }}
  .institution-card-meta
    span {{ item.organization }}
    span.institution-card-place
      MapPin.size-4
      span {{ item.city }}/{{ item.state }}
  span.institution-card-courses
    BookOpen.size-4
    span {{ item.courseCount ? count(item.courseCount, 'curso', 'cursos') : 'Em breve' }}
</template>

<style>
.gradua-home-institution-card {
  @apply card flex flex-col gap-2 transition hover:-translate-y-0.5 hover:border-brand hover:shadow-md;
  .institution-card-head { @apply flex items-start justify-between gap-2; }
  .institution-card-acronym { @apply font-display text-2xl font-bold text-brand; }
  .institution-card-category { @apply bg-brand-soft text-brand; }
  .institution-card-name { @apply line-clamp-2 text-sm font-medium; }
  .institution-card-meta { @apply flex flex-wrap gap-x-3 gap-y-1 text-xs text-muted-foreground; }
  .institution-card-place { @apply inline-flex items-center gap-1; }
  .institution-card-courses { @apply mt-auto inline-flex items-center gap-1.5 pt-2 text-xs font-semibold; }
}
</style>
