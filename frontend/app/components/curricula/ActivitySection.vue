<script setup lang="ts">
import type { CurriculumItem } from '~/types/gradua'

defineProps<{
  items: CurriculumItem[]
  informed: Record<string, number>
  countLabel: string
  open: boolean
}>()
const emit = defineEmits<{ change: [code: string, value: string] }>()

function onChange(code: string, event: Event) {
  emit('change', code, (event.target as HTMLInputElement).value)
}
</script>

<template lang="pug">
details.gradua-curricula-activity-section#activities(:open="open")
  summary.activity-section-head
    span Atividades
    span.activity-section-count {{ countLabel }}
  ul.activity-section-list
    li.activity-section-item(v-for="item in items" :id="`c-${item.code}`" :key="item.code")
      label.activity-section-name(:for="`h-${item.code}`") {{ item.name }}
      span.activity-section-field
        input.activity-section-hours(
          :id="`h-${item.code}`" type="number" min="0" max="9999" step="1" placeholder="0"
          :value="informed[item.code] ?? ''" @change="onChange(item.code, $event)")
        span.activity-section-required de {{ hours(item.hours) }}
</template>

<style>
.gradua-curricula-activity-section {
  @apply overflow-hidden rounded-xl border border-line bg-white;
  .activity-section-head { @apply flex cursor-pointer list-none items-center justify-between px-5 py-3.5 font-semibold hover:bg-canvas/60; }
  .activity-section-count { @apply text-sm font-medium text-muted-foreground; }
  .activity-section-list { @apply divide-y divide-line/70 border-t border-line px-5 py-3; }
  .activity-section-item { @apply flex flex-wrap items-center justify-between gap-3 py-2.5; }
  .activity-section-name { @apply text-sm; }
  .activity-section-field { @apply flex items-center gap-2; }
  .activity-section-hours { @apply field h-9 w-24 text-right; }
  .activity-section-required { @apply w-16 text-xs text-muted-foreground; }
}
</style>
