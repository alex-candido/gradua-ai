<script setup lang="ts">
import { CalendarArrowUp, EllipsisVertical, GripVertical } from '@lucide/vue'

// Cartão de cadeira que muda de semestre: alça de arrasto (computador) e "Mover para…" (todos).
export interface MoveOption { term: string, blocked?: string | null }

const props = withDefaults(defineProps<{ name: string, targets: MoveOption[], dragging?: boolean, busy?: boolean }>(), { dragging: false, busy: false })
const emit = defineEmits<{ dragstart: [event: DragEvent], dragend: [], move: [term: string] }>()
const movable = computed(() => props.targets.length > 0)
</script>

<template lang="pug">
.gradua-movable-chip(
  :class="{ 'is-movable': movable, 'is-dragging': dragging }" :draggable="movable && !busy"
  @dragstart="emit('dragstart', $event)" @dragend="emit('dragend')")
  span.movable-grip(v-if="movable" aria-hidden="true")
    GripVertical
  slot
  DropdownMenu(v-if="movable")
    DropdownMenuTrigger(as-child)
      button.movable-menu(type="button" :disabled="busy" :aria-label="`Mover ${name} para outro semestre`")
        EllipsisVertical
    DropdownMenuContent(align="end" class="w-56")
      DropdownMenuLabel Mover para…
      DropdownMenuItem(v-for="t in targets" :key="t.term" :disabled="!!t.blocked" @select="emit('move', t.term)")
        CalendarArrowUp
        span.movable-option
          span {{ t.term }}
          span.movable-blocked(v-if="t.blocked") Falta {{ t.blocked }} antes
</template>

<style>
.gradua-movable-chip {
  @apply relative;
  &.is-movable {
    @apply md:cursor-grab;
    .gradua-component-chip { @apply max-md:pr-9; }
  }
  &.is-dragging { @apply opacity-40; }
  .movable-grip {
    @apply pointer-events-none absolute top-1/2 -left-2.5 z-10 hidden -translate-y-1/2 rounded-md border bg-card p-0.5 text-muted-foreground shadow-sm [&_svg]:size-3.5;
  }
  &.is-movable:hover .movable-grip { @apply md:block; }
  &:hover .movable-menu { @apply opacity-100; }
  .movable-menu {
    @apply absolute top-1.5 right-1.5 grid size-7 place-items-center rounded-lg bg-card text-muted-foreground transition hover:bg-muted hover:text-foreground [&_svg]:size-4;
    @apply md:opacity-0 md:focus-visible:opacity-100 data-[state=open]:opacity-100;
    @apply focus-visible:ring-4 focus-visible:ring-ring/20 focus-visible:outline-none;
  }
}
/* O menu abre fora do cartão (portal): estes ficam soltos. */
.movable-option { @apply flex min-w-0 flex-col; }
.movable-blocked { @apply text-xs leading-snug text-muted-foreground; }
</style>
