<script setup lang="ts">
import { useMediaQuery } from '@vueuse/core'
import { ArrowLeft, ArrowRight, Clock, Info } from '@lucide/vue'

type Linked = { code: string, name: string }

defineProps<{
  item: { code: string, name: string, hours: number, badge: string } | null
  requires: Linked[]
  suggested: Linked[]
  unlocks: Linked[]
}>()
const emit = defineEmits<{ select: [code: string] }>()
const open = defineModel<boolean>('open', { default: false })
const wide = useMediaQuery('(min-width: 768px)')
</script>

<template lang="pug">
Sheet(v-model:open="open")
  SheetContent.gradua-component-sheet(:side="wide ? 'right' : 'bottom'")
    template(v-if="item")
      SheetHeader.component-sheet-head
        Badge.component-sheet-badge(variant="secondary") {{ item.badge }}
        SheetTitle.component-sheet-title {{ item.name }}
        SheetDescription.component-sheet-meta
          span {{ item.code }}
          span.component-sheet-hours
            Clock
            | {{ item.hours }} h
      .component-sheet-body
        section.component-sheet-section(v-if="$slots.default")
          slot
        section.component-sheet-section
          h3.component-sheet-label
            ArrowLeft
            | Exige
          p.component-sheet-empty(v-if="!requires.length && !suggested.length") Nenhum pré-requisito: dá para cursar desde o início.
          ul.component-sheet-list(v-else)
            li(v-for="r in requires" :key="r.code")
              button.component-sheet-link(type="button" @click="emit('select', r.code)") {{ r.name }}
            li(v-for="r in suggested" :key="r.code")
              button.component-sheet-link.is-suggested(type="button" @click="emit('select', r.code)")
                | {{ r.name }}
                span.component-sheet-tag sugerido
          p.component-sheet-note(v-if="suggested.length")
            Info
            | “Sugerido” não é oficial: o curso não publicou este pré-requisito.
        section.component-sheet-section
          h3.component-sheet-label
            ArrowRight
            | Libera
          p.component-sheet-empty(v-if="!unlocks.length") Nenhuma cadeira depende desta.
          ul.component-sheet-list(v-else)
            li(v-for="r in unlocks" :key="r.code")
              button.component-sheet-link(type="button" @click="emit('select', r.code)") {{ r.name }}
</template>

<style>
.gradua-component-sheet {
  @apply gap-0 max-md:max-h-[85dvh] max-md:rounded-t-3xl md:w-[420px] md:max-w-[420px];
  .component-sheet-head { @apply gap-2 border-b pb-4; }
  .component-sheet-badge { @apply w-fit; }
  .component-sheet-title { @apply pr-8 font-heading text-xl leading-snug font-bold text-balance; }
  .component-sheet-meta { @apply flex items-center gap-3 text-sm tabular-nums; }
  .component-sheet-hours { @apply inline-flex items-center gap-1 [&_svg]:size-3.5; }
  .component-sheet-body { @apply flex flex-col gap-6 overflow-y-auto p-4; }
  .component-sheet-label { @apply flex items-center gap-2 text-sm font-semibold [&_svg]:size-4 [&_svg]:text-primary; }
  .component-sheet-empty { @apply mt-2 text-sm text-muted-foreground; }
  .component-sheet-list { @apply mt-2 flex flex-col gap-1.5; }
  .component-sheet-link {
    @apply flex w-full items-center justify-between gap-2 rounded-xl border bg-card px-3 py-2.5 text-left text-sm font-medium transition;
    @apply hover:border-primary/40 focus-visible:ring-4 focus-visible:ring-ring/20 focus-visible:outline-none;
    &.is-suggested { @apply border-dashed; }
  }
  .component-sheet-tag { @apply shrink-0 rounded-full bg-highlight-soft px-2 py-0.5 text-xs font-medium text-highlight; }
  .component-sheet-note { @apply mt-2 flex gap-1.5 text-xs text-muted-foreground [&_svg]:mt-0.5 [&_svg]:size-3.5 [&_svg]:shrink-0; }
}
</style>
