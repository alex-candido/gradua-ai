<script setup lang="ts">
const props = withDefaults(defineProps<{
  name: string
  hours: number
  count: number
  when?: 'past' | 'current' | 'future'
  limit?: number
  progress?: string
}>(), { when: 'future', limit: 0 })

const overLimit = computed(() => props.limit > 0 && props.hours > props.limit)
</script>

<template lang="pug">
section.gradua-term-column(:class="[`is-${when}`, { 'is-over': overLimit }]" :aria-label="`Semestre ${name}`")
  header.term-head
    .term-title-row
      span.term-dot(aria-hidden="true")
      h3.term-title {{ name }}
      span.term-count(:aria-label="`${count} ${count === 1 ? 'cadeira' : 'cadeiras'}`") {{ count }}
      span.term-spacer
      slot(name="actions")
      Badge.term-now(v-if="when === 'current'") agora
    p.term-meta
      span(v-if="progress") {{ progress }}
      span.term-hours(:title="overLimit ? `Acima do limite de ${limit} h` : undefined") {{ hours }} h
  .term-body
    slot
</template>

<style>
.gradua-term-column {
  --term: var(--muted-foreground);
  @apply flex w-full flex-col gap-3 rounded-2xl border bg-muted/50 p-3;
  &.is-current { --term: var(--color-highlight); @apply border-highlight/40 bg-highlight-soft/40; }
  &.is-past { --term: var(--color-success); @apply border-success/20 bg-success-soft/40; }
  .term-head { @apply px-1; }
  .term-title-row { @apply flex items-center gap-2; }
  .term-dot { @apply size-2 shrink-0 rounded-full bg-(--term); }
  .term-title { @apply font-heading text-base font-bold; }
  .term-count { @apply rounded-md bg-card px-1.5 text-xs font-semibold text-muted-foreground tabular-nums ring-1 ring-border; }
  .term-spacer { @apply flex-1; }
  .term-now { @apply bg-highlight text-white; }
  .term-meta { @apply mt-1 flex justify-between gap-2 text-xs text-muted-foreground; span:only-child { @apply ml-auto; } }
  .term-hours { .is-over & { @apply font-semibold text-destructive; } }
  .term-body { @apply flex flex-col gap-2; }
}
</style>
