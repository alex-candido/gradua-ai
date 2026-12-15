<script setup lang="ts">
import { MapPin } from '@lucide/vue'
import type { InstitutionSummary } from '~/types/gradua'

defineProps<{ institution: InstitutionSummary, summary: string }>()
</script>

<template lang="pug">
header.gradua-institutions-header
  .header-title
    h1.header-acronym {{ institution.acronym }}
    span.badge.header-badge {{ institution.categoryLabel }}
    span.badge.header-badge.is-outline {{ institution.organization }}
  p.header-name {{ institution.name }}
  p.header-meta
    span.header-place
      MapPin.size-4
      span {{ institution.city }}/{{ institution.state }}
    span {{ summary }}
</template>

<style>
.gradua-institutions-header {
  @apply mt-4;
  .header-title { @apply flex flex-wrap items-center gap-2; }
  .header-acronym { @apply mr-1 font-display text-4xl font-bold tracking-tight text-brand; }
  .header-badge { @apply bg-brand-soft text-brand; }
  .header-badge.is-outline { @apply border border-line bg-white text-muted-foreground; }
  .header-name { @apply mt-1 text-lg font-medium; }
  .header-meta { @apply mt-2 flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted-foreground; }
  .header-place { @apply inline-flex items-center gap-1; }
}
</style>
