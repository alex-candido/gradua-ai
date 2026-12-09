<script setup lang="ts">
import type { CurriculumItem } from '~/types/gradua'

const props = defineProps<{
  anchor: string, title: string, countLabel: string, items: CurriculumItem[]
  complete?: boolean, open?: boolean, searchable?: boolean
}>()
const done = defineModel<string[]>({ required: true })
const q = ref('')
const visible = computed(() => !q.value ? props.items
  : props.items.filter(i => plain(`${i.name} ${i.code}`).includes(plain(q.value.trim()))))

function markAll() {
  done.value = [...new Set([...done.value, ...props.items.map(i => i.code)])]
}
</script>

<template lang="pug">
details.gradua-curricula-term-section(
  :id="anchor" :open="open"
  :class="{ 'is-complete': complete, 'is-searchable': searchable }")
  summary.term-section-head
    span.term-section-title {{ title }}
    span.term-section-count {{ countLabel }}
  .term-section-body
    input.term-section-search(
      v-if="searchable" v-model="q" type="search" placeholder="Buscar optativa"
      aria-label="Buscar optativa")
    button.term-section-all(v-else-if="!complete" type="button" @click="markAll") Marcar todas
    ul.term-section-list
      li(v-for="item in visible" :key="item.code")
        label.term-section-check(:id="`c-${item.code}`")
          input.term-section-box(v-model="done" type="checkbox" :value="item.code")
          span.term-section-name
            | {{ item.name }}
            span.term-section-req(v-if="item.prerequisites.length") Pré-requisitos: {{ item.prerequisites.join(', ') }}
            span.term-section-req.is-suggested(
              v-if="item.suggestedPrerequisites.length"
              title="Inferidos de outros cursos; o PPC deste curso não foi publicado"
            ) Sugeridos (não oficiais): {{ item.suggestedPrerequisites.join(', ') }}
          span.term-section-meta {{ item.code }} · {{ hours(item.hours) }}
</template>

<style>
.gradua-curricula-term-section {
  @apply overflow-hidden rounded-xl border border-line bg-white;
  .term-section-head { @apply flex cursor-pointer list-none items-center justify-between px-5 py-3.5 font-semibold hover:bg-canvas/60; }
  .term-section-count { @apply text-sm font-medium text-muted-foreground; }
  &.is-complete .term-section-count { @apply font-semibold text-success; }
  .term-section-body { @apply border-t border-line px-5 py-3; }
  .term-section-all { @apply mb-2 text-sm font-semibold text-brand hover:underline; }
  .term-section-search { @apply field mb-3 h-9 w-full; }
  .term-section-list { @apply divide-y divide-line/70; }
  &.is-searchable .term-section-list { @apply max-h-96 overflow-y-auto; }
  .term-section-check { @apply flex cursor-pointer items-center gap-3 py-2.5; }
  .term-section-box { @apply size-4 shrink-0 accent-success; }
  .term-section-name { @apply flex-1 text-sm; }
  .term-section-meta { @apply shrink-0 text-xs text-muted-foreground; }
  .term-section-req { @apply block text-xs text-muted-foreground; }
  .term-section-req.is-suggested { @apply italic text-highlight; }
  .term-section-check:has(:checked) .term-section-name { @apply text-muted-foreground line-through decoration-success/60; }
}
</style>
