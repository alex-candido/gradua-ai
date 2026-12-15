<script setup lang="ts">
import type { StartDraft } from '~/composables/useStartWizard'

const draft = defineModel<StartDraft>({ required: true })
const { terms, semester, now } = useEntryTerm(draft)
</script>

<template lang="pug">
.gradua-start-step
  .start-terms(role="radiogroup" aria-label="Período de ingresso")
    StartChoiceCard(
      v-for="t in terms" :key="t.term" compact :title="t.term" :meta="`${t.semester}º semestre`"
      :selected="draft.entry === t.term" @click="draft.entry = t.term")
  p.start-hint(v-if="semester > 0") Em {{ now }}, você está no #[strong.text-foreground {{ semester }}º semestre] do curso.
</template>
