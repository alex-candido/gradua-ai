<script setup lang="ts">
import type { StartDraft } from '~/composables/useStartWizard'

const draft = defineModel<StartDraft>({ required: true })
const { terms, semester, now } = useEntryTerm(draft)
</script>

<template lang="pug">
.gradua-start-step
  .start-terms(role="radiogroup" aria-label="Período de ingresso")
    button.start-term(
      v-for="t in terms" :key="t.term" type="button" role="radio" :aria-checked="draft.entry === t.term"
      :class="{ 'is-on': draft.entry === t.term }" @click="draft.entry = t.term")
      strong {{ t.term }}
      span {{ t.semester }}º sem.
  p.start-hint(v-if="semester > 0") Em {{ now }}, você está no #[strong.text-foreground {{ semester }}º semestre] do curso.
  p.start-hint(v-else) Cada período mostra em que semestre do curso você estaria hoje.
</template>
