<script setup lang="ts">
import { ArrowRight } from '@lucide/vue'

const props = defineProps<{ before: string | null, after: string | null }>()
const same = computed(() => props.before === props.after)
const later = computed(() => !!props.before && !!props.after && props.after > props.before)
</script>

<template lang="pug">
.gradua-graduation-change(:class="{ 'is-later': later, 'is-same': same }")
  p.change-label Formatura prevista
  .change-values(v-if="!same")
    span.change-before {{ before ?? '—' }}
    ArrowRight.change-arrow(aria-hidden="true")
    span.change-after {{ after ?? '—' }}
  .change-values(v-else)
    span.change-after {{ after ?? '—' }}
  p.change-text(v-if="same") A formatura continua em {{ after }}.
  p.change-text(v-else) A formatura passou de {{ before }} para {{ after }}.
</template>

<style>
.gradua-graduation-change {
  @apply flex flex-col items-center gap-2 rounded-2xl border bg-card p-6 text-center;
  .change-label { @apply text-sm text-muted-foreground; }
  .change-values { @apply flex items-center gap-3 font-heading text-3xl font-semibold tabular-nums; }
  .change-before { @apply text-muted-foreground line-through decoration-2; }
  .change-arrow { @apply size-6 text-muted-foreground; }
  .change-after { @apply text-primary; }
  &.is-later .change-after { @apply text-highlight; }
  .change-text { @apply text-sm text-muted-foreground; }
}
</style>
