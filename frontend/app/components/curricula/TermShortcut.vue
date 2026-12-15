<script setup lang="ts">
import type { CurriculumItem } from '~/types/gradua'

const props = defineProps<{ items: CurriculumItem[], terms: number[], current?: number }>()
const done = defineModel<string[]>({ required: true })
const term = ref(props.current ?? props.terms[0] ?? 1)

function apply() {
  done.value = [...new Set([...done.value, ...mandatoryBefore(props.items, term.value)])]
}
</script>

<template lang="pug">
form.gradua-curricula-term-shortcut(@submit.prevent="apply")
  .term-shortcut-row
    label.term-shortcut-label(for="term-shortcut") Em que semestre você está?
    select#term-shortcut.term-shortcut-select(v-model.number="term")
      option(v-for="n in terms" :key="n" :value="n") {{ n }}º semestre
    button.term-shortcut-apply(type="submit") Aplicar
  p.term-shortcut-hint(v-if="term > 1")
    | Marca as obrigatórias do 1º ao {{ term - 1 }}º. Depois, é só desmarcar o que ficou para trás.
  p.term-shortcut-hint(v-else) No 1º semestre ainda não há o que marcar.
</template>

<style>
.gradua-curricula-term-shortcut {
  @apply card space-y-1.5 px-5 py-4;
  .term-shortcut-row { @apply flex flex-wrap items-center gap-3; }
  .term-shortcut-label { @apply text-sm font-semibold; }
  .term-shortcut-select { @apply field h-9; }
  .term-shortcut-apply { @apply btn-primary h-9 px-4 text-sm; }
  .term-shortcut-hint { @apply text-xs text-muted-foreground; }
}
</style>
