<script setup lang="ts">
import { Check, X } from '@lucide/vue'

export interface FirstStep { key: string, title: string, text: string, done: boolean, action?: string }

const props = defineProps<{ steps: FirstStep[] }>()
const emit = defineEmits<{ act: [key: string], dismiss: [] }>()
const doneCount = computed(() => props.steps.filter(s => s.done).length)
</script>

<template lang="pug">
section.gradua-first-steps(aria-labelledby="first-steps-title")
  header.first-steps-head
    div
      h2#first-steps-title.first-steps-title Primeiros passos
      p.first-steps-sub Para o plano ficar com a sua cara.
    span.first-steps-count {{ doneCount }} de {{ steps.length }} feitos
    Button(variant="ghost" size="icon-sm" aria-label="Fechar os primeiros passos" @click="emit('dismiss')")
      X
  ol.first-steps-list
    li.first-steps-item(v-for="s in steps" :key="s.key" :class="{ 'is-done': s.done }")
      span.first-steps-mark(aria-hidden="true")
        Check(v-if="s.done")
      .first-steps-body
        p.first-steps-item-title {{ s.title }}
        p.first-steps-text(v-if="!s.done") {{ s.text }}
      Button(v-if="!s.done && s.action" size="sm" variant="outline" @click="emit('act', s.key)") {{ s.action }}
      span.sr-only(v-if="s.done") feito
</template>

<style>
.gradua-first-steps {
  @apply overflow-hidden rounded-2xl border bg-card;
  .first-steps-head { @apply flex items-start gap-3 border-b px-4 py-3; & > div { @apply min-w-0 flex-1; } }
  .first-steps-title { @apply font-semibold; }
  .first-steps-sub { @apply text-sm text-muted-foreground; }
  .first-steps-count { @apply mt-0.5 shrink-0 text-sm text-muted-foreground tabular-nums; }
  .first-steps-list { @apply divide-y; }
  .first-steps-item {
    @apply flex items-center gap-3 px-4 py-3;
    &.is-done .first-steps-item-title { @apply text-muted-foreground line-through; }
  }
  .first-steps-mark {
    @apply grid size-5 shrink-0 place-items-center self-start rounded-full border-2 border-border [&_svg]:size-3;
    .is-done & { @apply border-primary bg-primary text-primary-foreground; }
  }
  .first-steps-body { @apply min-w-0 flex-1; }
  .first-steps-item-title { @apply text-sm font-medium; }
  .first-steps-text { @apply text-sm text-muted-foreground; }
}
</style>
