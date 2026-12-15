<script setup lang="ts">
const open = defineModel<boolean>('open', { default: false })
const props = defineProps<{ term: string }>()
const { courses, results, hours, correcting, complete, saving, failed, outcome, save } = useResultsSheet(open, toRef(props, 'term'))
</script>

<template lang="pug">
PanelSheet(
  v-model:open="open" :title="correcting ? `Resultados de ${term}` : `Como foi ${term}?`"
  :description="outcome ? 'O plano foi refeito com o que você contou.' : 'Diga como foi cada cadeira. O plano é refeito ao salvar.'")
  .gradua-results-sheet
    GraduationChange(v-if="outcome" :before="outcome.before" :after="outcome.after")
    template(v-else)
      ResultList(v-model:results="results" v-model:hours="hours" :courses="courses")
      p.results-error(v-if="failed" role="alert") Não deu para salvar. Tente de novo.
  template(#footer)
    Button.w-full(v-if="outcome" @click="open = false") Ver o plano
    Button.w-full(v-else :disabled="!complete || saving" @click="save") {{ saving ? 'Salvando…' : 'Salvar e refazer o plano' }}
</template>

<style>
.gradua-results-sheet {
  @apply flex flex-col gap-4;
  .results-error { @apply text-sm text-destructive; }
}
</style>
