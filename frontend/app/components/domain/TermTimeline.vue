<script setup lang="ts" generic="T extends { key: string, name: string, hours: number, count: number }">
import { ChevronLeft, ChevronRight } from '@lucide/vue'

const props = defineProps<{ terms: readonly T[], label?: string }>()
defineSlots<{ term(props: { term: T, index: number }): unknown }>()
const { track, canBack, canForward, scroll, update } = useTimelineScroll()
watch(() => props.terms, () => nextTick(update), { deep: true })
</script>

<template lang="pug">
section.gradua-term-timeline(:aria-label="label ?? 'Semestres'")
  .timeline-controls
    Button.rounded-full(variant="outline" size="icon-sm" :disabled="!canBack" aria-label="Semestres anteriores" @click="scroll(-1)")
      ChevronLeft
    Button.rounded-full(variant="outline" size="icon-sm" :disabled="!canForward" aria-label="Próximos semestres" @click="scroll(1)")
      ChevronRight
  p.timeline-hint(v-if="terms.length > 1") {{ terms.length }} semestres · deslize para o lado
  ol.timeline-track(ref="track")
    li.timeline-item(v-for="(term, index) in terms" :key="term.key")
      slot(name="term" :term="term" :index="index")
</template>

<style>
.gradua-term-timeline {
  @apply relative;
  .timeline-controls { @apply mb-3 hidden justify-end gap-2 md:flex; }
  .timeline-hint { @apply mb-2 text-xs text-muted-foreground md:hidden; }
  .timeline-track {
    @apply -mx-4 flex snap-x snap-mandatory scroll-px-4 gap-3 overflow-x-auto scroll-smooth px-4 pb-3 md:mx-0 md:scroll-px-0 md:px-0;
    scrollbar-width: thin;
  }
  .timeline-item { @apply w-[85%] shrink-0 snap-start sm:w-64; }
}
</style>
