<script setup lang="ts">
import { Pencil } from '@lucide/vue'
import type { StartStep } from '~/composables/useStartWizard'

const props = defineProps<{ steps: StartStep[], index: number, trail: { step: StartStep, label: string }[] }>()
const emit = defineEmits<{ go: [step: StartStep] }>()
const currentLabel = computed(() => START_STEP_LABELS[props.steps[props.index]!])
</script>

<template lang="pug">
.gradua-start-steps
  .steps-bar(role="progressbar" :aria-valuenow="index + 1" aria-valuemin="1" :aria-valuemax="steps.length" :aria-label="`Passo ${index + 1} de ${steps.length}`")
    span.steps-segment(v-for="(s, i) in steps" :key="s" :class="{ 'is-done': i < index, 'is-active': i === index }")
  .steps-row
    p.steps-caption Passo {{ index + 1 }} de {{ steps.length }} · #[strong {{ currentLabel }}]
    nav.steps-trail(v-if="trail.length" aria-label="Suas respostas")
      button.steps-trail-item(v-for="t in trail" :key="t.step" type="button" :title="`Corrigir: ${START_STEP_LABELS[t.step]}`" @click="emit('go', t.step)")
        span {{ t.label }}
        Pencil
</template>

<style>
.gradua-start-steps {
  @apply space-y-2;
  .steps-bar { @apply flex gap-1.5; }
  .steps-segment {
    @apply h-1.5 flex-1 rounded-full bg-foreground/10 transition-colors duration-300;
    &.is-done { @apply bg-primary; }
    &.is-active { @apply bg-primary/40; }
  }
  .steps-row { @apply flex items-center gap-3 max-sm:flex-col max-sm:items-stretch max-sm:gap-2; }
  .steps-caption { @apply shrink-0 text-xs text-muted-foreground; strong { @apply text-foreground; } }
  .steps-trail { @apply -mx-1 flex min-w-0 flex-1 items-center gap-1.5 overflow-x-auto px-1 [scrollbar-width:none] sm:[&>:first-child]:ml-auto; }
  .steps-trail-item {
    @apply inline-flex max-w-56 shrink-0 items-center gap-1.5 rounded-full bg-secondary px-2.5 py-1 text-xs font-medium text-primary transition hover:bg-primary hover:text-primary-foreground;
    span { @apply truncate; }
    svg { @apply size-3 shrink-0 opacity-60; }
  }
}
</style>
