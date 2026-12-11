<script setup lang="ts">
import { Check, Lock, Pin, X } from '@lucide/vue'

export type ChipStatus = 'done' | 'current' | 'planned' | 'available' | 'blocked' | 'failed'

const props = withDefaults(defineProps<{
  name: string
  status: ChipStatus
  code?: string
  hours?: number
  pinned?: boolean
  compact?: boolean
}>(), { code: '', hours: 0 })

const labels: Record<ChipStatus, string> = {
  done: 'Feita', current: 'Cursando', planned: 'Planejada', available: 'Disponível', blocked: 'Falta pré-requisito', failed: 'Reprovada',
}
const statusLabel = computed(() => labels[props.status])
</script>

<template lang="pug">
button.gradua-component-chip(type="button" :class="[`is-${status}`, { 'is-compact': compact }]" :aria-label="`${name}, ${statusLabel}`")
  span.chip-dot(aria-hidden="true")
    Check(v-if="status === 'done'")
    Lock(v-else-if="status === 'blocked'")
    X(v-else-if="status === 'failed'")
  span.chip-body
    span.chip-name {{ name }}
    span.chip-meta(v-if="!compact")
      span(v-if="code") {{ code }}
      span(v-if="hours") {{ hours }} h
      span.chip-status {{ statusLabel }}
  Pin.chip-pin(v-if="pinned" aria-label="Fixada")
</template>

<style>
.gradua-component-chip {
  --chip: var(--primary);
  --chip-soft: var(--secondary);
  @apply flex w-full items-center gap-2.5 rounded-xl border bg-card px-3 py-2.5 text-left transition;
  &:hover { @apply border-(--chip)/50 shadow-sm; }
  &:focus-visible { @apply ring-4 ring-ring/20 outline-none; }
  &.is-done { --chip: var(--color-success); --chip-soft: var(--color-success-soft); }
  &.is-current { --chip: var(--color-highlight); --chip-soft: var(--color-highlight-soft); }
  &.is-available { --chip: var(--primary); --chip-soft: var(--card); @apply border-dashed border-primary/40; }
  &.is-blocked { --chip: var(--color-blocked); --chip-soft: var(--color-blocked-soft); @apply bg-muted/60 text-muted-foreground; }
  &.is-failed { --chip: var(--destructive); --chip-soft: color-mix(in oklab, var(--destructive) 12%, white); }
  &.is-done, &.is-current, &.is-failed { @apply border-(--chip)/25 bg-(--chip-soft); }
  &.is-compact { @apply gap-2 rounded-lg px-2.5 py-1.5; }

  .chip-dot {
    @apply grid size-5 shrink-0 place-items-center rounded-full border-2 border-(--chip) text-white [&_svg]:size-3;
    .is-done &, .is-failed & { @apply bg-(--chip); }
    .is-current & { @apply border-[3px] bg-card; }
    .is-blocked & { @apply border-0 text-(--chip) [&_svg]:size-3.5; }
    .is-compact & { @apply size-4 [&_svg]:size-2.5; }
  }
  .chip-body { @apply flex min-w-0 flex-1 flex-col; }
  .chip-name { @apply truncate text-sm font-medium; .is-compact & { @apply text-xs; } }
  .chip-meta { @apply mt-0.5 flex gap-2 text-xs text-muted-foreground; }
  .chip-status { @apply font-medium text-(--chip); .is-blocked & { @apply text-muted-foreground; } }
  .chip-pin { @apply size-3.5 shrink-0 rotate-45 text-primary; }
}
</style>
