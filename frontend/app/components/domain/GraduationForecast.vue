<script setup lang="ts">
import { ArrowRight, TrendingDown, TrendingUp } from '@lucide/vue'

const props = defineProps<{ term: string, previous?: string, remaining?: number }>()
const trend = computed(() => {
  if (!props.previous || props.previous === props.term) return null
  return props.term < props.previous ? 'better' : 'worse'
})
</script>

<template lang="pug">
.gradua-graduation-forecast(:class="trend ? `is-${trend}` : ''")
  p.forecast-label Formatura prevista
  .forecast-value
    template(v-if="trend")
      span.forecast-previous {{ previous }}
      ArrowRight.forecast-arrow
    span.forecast-term {{ term }}
  p.forecast-foot
    Badge.forecast-trend(v-if="trend" variant="outline")
      TrendingUp(v-if="trend === 'better'")
      TrendingDown(v-else)
      | {{ trend === 'better' ? 'mais cedo' : 'mais tarde' }}
    span(v-if="remaining !== undefined") {{ remaining }} {{ remaining === 1 ? 'semestre' : 'semestres' }} pela frente
</template>

<style>
.gradua-graduation-forecast {
  @apply flex flex-col gap-1 rounded-2xl border bg-card p-5;
  .forecast-label { @apply text-sm text-muted-foreground; }
  .forecast-value { @apply flex items-center gap-2; }
  .forecast-term { @apply font-heading text-4xl font-bold tracking-tight text-primary; .is-worse & { @apply text-highlight; } .is-better & { @apply text-success; } }
  .forecast-previous { @apply font-heading text-2xl font-bold text-muted-foreground line-through decoration-2; }
  .forecast-arrow { @apply size-5 text-muted-foreground; }
  .forecast-foot { @apply mt-1 flex flex-wrap items-center gap-2 text-xs text-muted-foreground; }
  .forecast-trend {
    @apply gap-1 [&_svg]:size-3.5;
    .is-better & { @apply border-success/30 bg-success-soft text-success; }
    .is-worse & { @apply border-highlight/30 bg-highlight-soft text-highlight; }
  }
}
</style>
