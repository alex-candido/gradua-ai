<script setup lang="ts">
import { useMediaQuery } from '@vueuse/core'
import { Check, ChevronsUpDown, CircleSlash, Plus } from '@lucide/vue'

export interface SwitcherCourse { id: string, name: string, institution: string, curriculum: string, percent: number }

defineProps<{ courses: SwitcherCourse[], currentId: string }>()
const emit = defineEmits<{ select: [id: string], add: [], close: [] }>()
const wide = useMediaQuery('(min-width: 768px)')
const sheet = ref(false)
function pick(event: 'select' | 'add' | 'close', id = '') {
  sheet.value = false
  if (event === 'select') emit('select', id)
  else if (event === 'add') emit('add')
  else emit('close')
}
</script>

<template lang="pug">
.gradua-course-switcher
  DropdownMenu(v-if="wide")
    DropdownMenuTrigger(as-child)
      button.switcher-trigger(type="button" aria-label="Trocar de curso")
        slot
        ChevronsUpDown.switcher-chevron
    DropdownMenuContent.w-80(align="start")
      DropdownMenuLabel.switcher-label Seus cursos
      DropdownMenuItem.switcher-item(v-for="c in courses" :key="c.id" @select="pick('select', c.id)")
        span.switcher-badge {{ c.institution }}
        span.switcher-text
          span.switcher-name {{ c.name }}
          span.switcher-meta {{ c.curriculum }} · {{ c.percent }}% feito
        Check.switcher-check(v-if="c.id === currentId")
      DropdownMenuSeparator
      DropdownMenuItem(@select="pick('add')")
        Plus
        | Adicionar outro curso
      DropdownMenuItem.text-destructive(@select="pick('close')")
        CircleSlash.text-destructive
        | Encerrar este curso
  template(v-else)
    button.switcher-trigger(type="button" aria-label="Trocar de curso" @click="sheet = true")
      slot
      ChevronsUpDown.switcher-chevron
    PanelSheet(v-model:open="sheet" title="Seus cursos")
      ul.switcher-list
        li(v-for="c in courses" :key="c.id")
          button.switcher-row(type="button" :class="{ 'is-current': c.id === currentId }" @click="pick('select', c.id)")
            span.switcher-badge {{ c.institution }}
            span.switcher-text
              span.switcher-name {{ c.name }}
              span.switcher-meta {{ c.curriculum }} · {{ c.percent }}% feito
            Check.switcher-check(v-if="c.id === currentId")
      .switcher-actions
        Button(variant="outline" @click="pick('add')")
          Plus(data-icon="inline-start")
          | Adicionar outro curso
        Button.text-destructive(variant="ghost" @click="pick('close')")
          CircleSlash(data-icon="inline-start")
          | Encerrar este curso
</template>

<style>
.gradua-course-switcher { @apply flex min-w-0; }
.switcher-trigger {
  @apply flex min-w-0 items-center gap-2 rounded-lg px-1.5 py-1 text-left transition outline-none hover:bg-secondary focus-visible:ring-2 focus-visible:ring-ring;
}
.switcher-chevron { @apply size-4 shrink-0 text-muted-foreground; }
.switcher-label { @apply text-xs font-medium text-muted-foreground; }
.switcher-item { @apply gap-3 py-2; }
.switcher-badge { @apply grid h-8 min-w-10 shrink-0 place-items-center rounded-lg bg-secondary px-1.5 text-xs font-bold text-primary; }
.switcher-text { @apply flex min-w-0 flex-1 flex-col; }
.switcher-name { @apply truncate text-sm font-medium; }
.switcher-meta { @apply text-xs text-muted-foreground tabular-nums; }
.switcher-check { @apply size-4 shrink-0 text-primary; }
.switcher-list { @apply flex flex-col gap-2; }
.switcher-row {
  @apply flex w-full items-center gap-3 rounded-xl border bg-card p-3 text-left transition hover:border-primary/40;
  &.is-current { @apply border-primary bg-secondary/40; }
}
.switcher-actions { @apply flex flex-col gap-2 border-t pt-4; }
</style>
