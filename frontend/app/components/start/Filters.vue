<script setup lang="ts">
import { SlidersHorizontal } from '@lucide/vue'
import { useMediaQuery } from '@vueuse/core'

defineProps<{ label: string, options: { value: string, label: string, disabled?: boolean }[], active: number, total: number }>()
const model = defineModel<string>({ required: true })
const emit = defineEmits<{ clear: [] }>()
// No computador os selects ficam à vista; a folha por baixo é só do celular.
const desktop = useMediaQuery('(min-width: 640px)')
</script>

<template lang="pug">
.gradua-start-filters
  .filters-pills(role="group" :aria-label="label")
    button.filters-pill(
      v-for="o in options" :key="o.value" type="button" :aria-pressed="model === o.value" :disabled="o.disabled"
      :class="{ 'is-on': model === o.value }" @click="model = o.value") {{ o.label }}
  .filters-inline(v-if="$slots.default && desktop")
    slot
  Sheet(v-else-if="$slots.default")
    SheetTrigger(as-child)
      Button.filters-more(variant="outline" size="sm")
        SlidersHorizontal(data-icon="inline-start")
        | Filtros
        span.gradua-button-count(v-if="active") {{ active }}
    SheetContent.gradua-start-filters-sheet(side="bottom")
      SheetHeader
        SheetTitle Filtros
      .filters-sheet-body
        slot
      SheetFooter.filters-sheet-footer
        Button(variant="ghost" :disabled="!active" @click="emit('clear')") Limpar
        SheetClose(as-child)
          Button Ver {{ total }}
</template>

<style>
.gradua-start-filters {
  @apply flex items-center gap-2;
  .filters-pills { @apply -mx-1 flex min-w-0 flex-1 gap-1.5 overflow-x-auto px-1 py-0.5 [scrollbar-width:none] sm:flex-wrap; }
  .filters-pill {
    @apply shrink-0 rounded-full border bg-card px-3 py-1.5 text-sm transition hover:border-primary/40 max-sm:py-2;
    &.is-on { @apply border-primary bg-primary text-primary-foreground; }
    &:disabled { @apply opacity-40; }
  }
  .filters-more { @apply shrink-0 self-start; }
  .filters-inline {
    @apply flex shrink-0 items-center gap-2;
    .filters-field { @apply w-44; }
    label { @apply sr-only; }
  }
}
.gradua-start-filters-sheet {
  @apply mx-auto max-w-lg rounded-t-3xl;
  .filters-sheet-body { @apply space-y-4 px-4; }
  .filters-field { @apply flex flex-col gap-2; }
  .filters-sheet-footer { @apply flex-row justify-between; }
}
</style>
