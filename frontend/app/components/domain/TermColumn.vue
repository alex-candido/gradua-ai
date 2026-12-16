<script setup lang="ts">
const props = withDefaults(defineProps<{
  name: string
  hours: number
  count: number
  when?: 'past' | 'current' | 'future'
  limit?: number
  progress?: string
  /** Durante o arrasto: aceita soltar, o cartão está por cima, ou não aceita. */
  drop?: '' | 'target' | 'over' | 'off'
  /** Horas que o semestre teria com a cadeira arrastada. */
  dropHours?: number
  /** Por que a coluna não aceita a cadeira arrastada. */
  dropNote?: string
}>(), { when: 'future', limit: 0, drop: '', dropHours: 0, dropNote: '' })

const overLimit = computed(() => props.limit > 0 && props.hours > props.limit)
</script>

<template lang="pug">
section.gradua-term-column(:class="[`is-${when}`, { 'is-over': overLimit }, drop && `is-drop-${drop}`]" :aria-label="`Semestre ${name}`")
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
    p.term-drop(v-if="drop === 'over'" role="status") Soltar em {{ name }} · fica com {{ dropHours }} h
    p.term-drop.is-blocked(v-else-if="drop === 'off' && dropNote") {{ dropNote }}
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
  transition: background-color .15s, border-color .15s, opacity .15s;
  &.is-drop-target { @apply border-dashed border-primary/50; }
  &.is-drop-over { @apply border-solid border-primary bg-primary/10 ring-4 ring-primary/10; }
  &.is-drop-off { @apply opacity-45; }
  .term-drop {
    @apply rounded-xl border border-dashed border-primary bg-card/80 px-3 py-2 text-center text-xs font-semibold text-primary;
    &.is-blocked { @apply border-muted-foreground/40 text-muted-foreground; }
  }
}
</style>
