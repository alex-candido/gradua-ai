<script setup lang="ts">
import { useMediaQuery } from '@vueuse/core'

defineProps<{ title: string, description?: string, wide?: boolean }>()
const open = defineModel<boolean>('open', { default: false })
const large = useMediaQuery('(min-width: 768px)')
</script>

<template lang="pug">
Sheet(v-model:open="open")
  SheetContent.gradua-panel-sheet(:side="large ? 'right' : 'bottom'" :class="{ 'is-wide': wide }")
    span.panel-sheet-grip(v-if="!large" aria-hidden="true")
    SheetHeader.panel-sheet-head
      SheetTitle.panel-sheet-title {{ title }}
      SheetDescription(v-if="description") {{ description }}
    .panel-sheet-body
      slot
    SheetFooter.panel-sheet-foot(v-if="$slots.footer")
      slot(name="footer")
</template>

<style>
.gradua-panel-sheet {
  @apply gap-0 max-md:max-h-[90dvh] max-md:rounded-t-3xl md:w-[440px] md:max-w-[440px];
  &.is-wide { @apply md:w-[600px] md:max-w-[600px]; }
  .panel-sheet-grip { @apply mx-auto mt-2 h-1.5 w-12 shrink-0 rounded-full bg-muted; }
  .panel-sheet-head { @apply gap-1 border-b pb-4; }
  .panel-sheet-title { @apply pr-8 font-heading text-xl font-bold; }
  .panel-sheet-body { @apply flex flex-1 flex-col gap-6 overflow-y-auto p-4; }
  .panel-sheet-foot { @apply border-t p-4; }
}
</style>
