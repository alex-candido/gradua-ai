<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'

const props = defineProps<{ editTo: RouteLocationRaw, course: string, context: string, summary: string }>()
function printPlan() {
  window.print()
}
</script>

<template lang="pug">
.gradua-plan-actions
  button.btn-secondary.actions-print(type="button" @click="printPlan") Salvar como PDF
  NuxtLink.btn-secondary(:to="editTo") Editar o que cursei
</template>

<style>
.gradua-plan-actions {
  @apply flex flex-wrap items-center gap-2;
  .btn-primary { @apply gap-2; }
  .actions-name { @apply flex gap-2; }
  .actions-input { @apply field h-10 w-56; }
  .actions-saved { @apply flex items-center gap-3 text-sm font-semibold text-success; }
  .actions-link { @apply font-medium text-brand hover:underline; }
}
</style>
