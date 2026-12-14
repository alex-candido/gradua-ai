<script setup lang="ts">
const open = defineModel<boolean>('open', { default: false })
const { draft, curriculum, check, semester, changed, saving, failed, save } = useHistorySheet(open)
</script>

<template lang="pug">
PanelSheet(v-model:open="open" wide title="Seu histórico" description="As cadeiras que você já fez neste curso. O plano é refeito ao salvar.")
  .gradua-history-sheet
    StartStepCompleted(v-model="draft" :curriculum="curriculum" :check="check" :loading="!curriculum" :semester="semester")
    p.history-error(v-if="failed" role="alert") Não deu para salvar. Tente de novo.
  template(#footer)
    Button.w-full(:disabled="!changed || saving" @click="save") {{ saving ? 'Salvando…' : 'Salvar e refazer o plano' }}
</template>

<style>
.gradua-history-sheet {
  @apply flex flex-col gap-4;
  .history-error { @apply text-sm text-destructive; }
}
</style>
