<script setup lang="ts">
const open = defineModel<boolean>('open', { default: false })
const { term, courses, available, selected, saving, failed, confirm, skip } = useEnrollmentSheet(open)
</script>

<template lang="pug">
PanelSheet(v-model:open="open" :title="`Matrícula de ${term}`" description="Desmarque o que você não pegou e adicione o que faltar.")
  .gradua-enrollment-sheet
    EnrollmentList(v-model="selected" :courses="courses" :available="available")
    p.enrollment-error(v-if="failed" role="alert") Não deu para salvar. Tente de novo.
  template(#footer)
    .enrollment-footer
      Button.w-full(:disabled="!selected.length || !!saving" @click="confirm") {{ saving === 'confirm' ? 'Salvando…' : 'Confirmar matrícula' }}
      Button.w-full(variant="ghost" :disabled="!!saving" @click="skip") {{ saving === 'skip' ? 'Salvando…' : 'Não vou cursar este semestre' }}
</template>

<style>
.gradua-enrollment-sheet {
  @apply flex flex-col gap-4;
  .enrollment-error { @apply text-sm text-destructive; }
}
.enrollment-footer { @apply flex w-full flex-col gap-2; }
</style>
