<script setup lang="ts">
import { ChevronDown } from '@lucide/vue'

defineProps<{ title: string, count: number }>()
const open = defineModel<boolean>('open', { default: true })
</script>

<template lang="pug">
Collapsible.gradua-course-group(v-model:open="open")
  CollapsibleTrigger.course-group-head
    span.course-group-title {{ title }}
    span.course-group-count {{ count }} {{ count === 1 ? 'curso' : 'cursos' }}
    ChevronDown.course-group-chevron(:class="{ 'is-open': open }")
  CollapsibleContent
    .course-group-grid
      slot
</template>

<style>
.gradua-course-group {
  @apply border-t py-4 first:border-t-0;
  .course-group-head { @apply flex w-full items-center gap-3 rounded-lg py-1 text-left outline-none focus-visible:ring-4 focus-visible:ring-ring/20; }
  .course-group-title { @apply font-heading text-lg font-semibold; }
  .course-group-count { @apply rounded-full bg-muted px-2 py-0.5 text-xs font-medium text-muted-foreground tabular-nums; }
  .course-group-chevron { @apply ml-auto size-4 text-muted-foreground transition-transform; }
  .course-group-chevron:not(.is-open) { @apply -rotate-90; }
  .course-group-grid { @apply mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-3; }
}
</style>
