<script setup lang="ts">
import { ArrowLeftRight, Ban, Check, Clock, Lock, Minus, Pin, X } from '@lucide/vue'

export type ChipStatus = 'done' | 'current' | 'planned' | 'available' | 'blocked' | 'failed' | 'withdrawn' | 'catalog'

const props = withDefaults(defineProps<{
  name: string
  status: ChipStatus
  code?: string
  hours?: number
  detail?: string
  pinned?: boolean
  adjustment?: 'pin' | 'defer' | 'drop' | ''
  /** No cenário: onde a cadeira está no plano principal ("2027.1", ou "fora do plano"). */
  moved?: string
}>(), { code: '', hours: 0, detail: '', adjustment: '', moved: '' })

const labels: Record<ChipStatus, string> = {
  done: 'Feita', current: 'Cursando', planned: 'Planejada', available: 'A fazer', blocked: 'Falta pré-requisito', failed: 'Reprovada', withdrawn: 'Trancada', catalog: '',
}
const statusLabel = computed(() => labels[props.status])
</script>

<template lang="pug">
button.gradua-component-chip(type="button" :class="`is-${status}`" :aria-label="statusLabel ? `${name}, ${statusLabel}` : name")
  span.chip-dot(v-if="status !== 'catalog'" aria-hidden="true")
    Check(v-if="status === 'done'")
    Lock(v-else-if="status === 'blocked'")
    X(v-else-if="status === 'failed'")
    Minus(v-else-if="status === 'withdrawn'")
  span.chip-body
    span.chip-name(:title="name") {{ name }}
    span.chip-meta
      span(v-if="code") {{ code }}
      span(v-if="hours") {{ hours }} h
      span.chip-status(v-if="statusLabel") {{ statusLabel }}
    span.chip-detail(v-if="detail") {{ detail }}
    span.chip-moved(v-if="moved")
      ArrowLeftRight(aria-hidden="true")
      | Mudou · no principal: {{ moved }}
  Pin.chip-pin.is-pin(v-if="pinned || adjustment === 'pin'" aria-label="Fixada")
  Clock.chip-pin(v-else-if="adjustment === 'defer'" aria-label="Adiada")
  Ban.chip-pin(v-else-if="adjustment === 'drop'" aria-label="Fora do plano")
</template>

<style>
.gradua-component-chip {
  --chip: var(--primary);
  --chip-soft: var(--secondary);
  @apply flex w-full items-start gap-2.5 rounded-xl border bg-card px-3 py-2.5 text-left transition;
  &:hover { @apply border-(--chip)/50 shadow-sm; }
  &:focus-visible { @apply ring-4 ring-ring/20 outline-none; }
  &.is-done { --chip: var(--color-success); --chip-soft: var(--color-success-soft); }
  &.is-current { --chip: var(--color-highlight); --chip-soft: var(--color-highlight-soft); }
  &.is-available { --chip: var(--primary); --chip-soft: var(--card); @apply border-dashed border-primary/40; }
  &.is-withdrawn { --chip: var(--color-blocked); --chip-soft: var(--color-blocked-soft); @apply bg-muted/60; }
  &.is-blocked { --chip: var(--color-blocked); --chip-soft: var(--color-blocked-soft); @apply bg-muted/60 text-muted-foreground; }
  &.is-failed { --chip: var(--destructive); --chip-soft: color-mix(in oklab, var(--destructive) 12%, white); }
  &.is-done, &.is-current, &.is-failed { @apply border-(--chip)/25 bg-(--chip-soft); }

  .chip-dot {
    @apply mt-0.5 grid size-5 shrink-0 place-items-center rounded-full border-2 border-(--chip) text-white [&_svg]:size-3;
    .is-done &, .is-failed & { @apply bg-(--chip); }
    .is-current & { @apply border-[3px] bg-card; }
    .is-planned & { @apply border-primary/30 bg-secondary; }
    .is-blocked & { @apply border-0 text-(--chip) [&_svg]:size-3.5; }
  }
  .chip-body { @apply flex min-w-0 flex-1 flex-col; }
  .chip-name { @apply line-clamp-2 text-sm leading-snug font-medium; }
  .chip-meta { @apply mt-0.5 flex flex-wrap gap-x-2 text-xs text-muted-foreground; }
  .chip-status { @apply font-medium text-(--chip); .is-blocked & { @apply text-muted-foreground; } }
  .chip-detail { @apply mt-1 text-xs text-muted-foreground; }
  .chip-moved { @apply mt-1 inline-flex w-fit items-center gap-1 rounded-full bg-highlight-soft px-1.5 py-0.5 text-[11px] font-medium text-highlight [&_svg]:size-3; }
  .chip-pin { @apply size-3.5 shrink-0 text-primary; &.is-pin { @apply rotate-45; } }
}
</style>
