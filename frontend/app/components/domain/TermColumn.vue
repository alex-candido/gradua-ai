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
      h3.term-title {{ name }}
      slot(name="actions")
      Badge.term-now(v-if="when === 'current'") agora
      Badge.term-done(v-else-if="when === 'past'" variant="secondary") cursado
    p.term-meta
      span {{ progress ?? `${count} ${count === 1 ? 'cadeira' : 'cadeiras'}` }}
      span.term-hours(:title="overLimit ? `Acima do limite de ${limit} h` : undefined") {{ hours }} h
  .term-body
    slot
</template>

<style>
.gradua-term-column {
  @apply flex w-full flex-col gap-3 rounded-2xl border bg-muted/50 p-3;
  &.is-current { @apply border-highlight/40 bg-highlight-soft/40 ring-4 ring-highlight/10; }
  &.is-past { @apply border-success/20 bg-success-soft/40; }
  .term-head { @apply px-1; }
  .term-title-row { @apply flex items-center justify-between gap-2; }
  .term-title { @apply font-heading text-lg font-bold; }
  .term-now { @apply bg-highlight text-white; }
  .term-done { @apply bg-success-soft text-success; }
  .term-meta { @apply mt-0.5 flex justify-between text-xs text-muted-foreground; }
  .term-hours { .is-over & { @apply font-semibold text-destructive; } }
  .term-body { @apply flex flex-col gap-2; }
}
</style>
