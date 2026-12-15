<script setup lang="ts">
import { Check } from '@lucide/vue'

defineProps<{ title: string, meta?: string, mark?: string, selected?: boolean, badge?: string, compact?: boolean }>()
</script>

<template lang="pug">
button.gradua-choice-card(type="button" role="radio" :class="{ 'is-selected': selected, 'is-compact': compact }" :aria-checked="!!selected")
  span.choice-mark(v-if="mark") {{ mark }}
  span.choice-body
    span.choice-title {{ title }}
    span.choice-meta(v-if="meta") {{ meta }}
    Badge.choice-badge(v-if="badge" variant="secondary") {{ badge }}
  span.choice-check(aria-hidden="true")
    Check
</template>

<style>
.gradua-choice-card {
  @apply relative flex w-full items-start gap-3 rounded-2xl border-2 border-border bg-card p-4 text-left transition duration-200;
  &:hover { @apply border-primary/40 shadow-md shadow-primary/5; }
  &:focus-visible { @apply ring-4 ring-ring/20 outline-none; }
  &.is-selected { @apply border-primary bg-secondary/50; }
  .choice-mark { @apply grid size-11 shrink-0 place-items-center overflow-hidden rounded-xl bg-primary px-1 font-heading text-[0.7rem] font-bold text-primary-foreground; }
  .choice-body { @apply flex min-h-11 min-w-0 flex-1 flex-col justify-center; }
  .choice-title { @apply line-clamp-2 font-medium leading-snug; }
  .choice-meta { @apply mt-0.5 text-sm text-muted-foreground; }
  .choice-badge { @apply mt-1.5 self-start; }
  &.is-compact {
    @apply min-h-14 flex-col items-center justify-center gap-0 px-2 py-2.5 text-center;
    .choice-body { @apply min-h-0 items-center; }
    .choice-title { @apply text-sm font-semibold; }
    .choice-meta { @apply text-xs; }
    .choice-check { @apply absolute top-1.5 right-1.5 mt-0 size-4 [&_svg]:size-2.5; }
    &:not(.is-selected) .choice-check { @apply opacity-0; }
    &:disabled { @apply cursor-not-allowed border-dashed opacity-50 hover:border-border hover:shadow-none; }
  }
  .choice-check {
    @apply mt-2.5 grid size-6 shrink-0 scale-75 place-items-center rounded-full border-2 text-transparent transition [&_svg]:size-3.5;
    .is-selected & { @apply scale-100 border-primary bg-primary text-primary-foreground; }
  }
}
</style>
