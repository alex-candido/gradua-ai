<script setup lang="ts">
import { Bookmark } from '@lucide/vue'
import type { RouteLocationRaw } from 'vue-router'

const props = defineProps<{ editTo: RouteLocationRaw, course: string, context: string, summary: string }>()
const { save } = useSavedPlans()
const naming = ref(false)
const saved = ref(false)
const name = ref(props.course)
const input = ref<HTMLInputElement>()

async function startNaming() {
  naming.value = true
  await nextTick()
  input.value?.select()
}

function submit() {
  save({ name: name.value.trim() || props.course, course: props.course, context: props.context,
    summary: props.summary, url: location.pathname + location.search })
  naming.value = false
  saved.value = true
}

function printPlan() {
  window.print()
}
</script>

<template lang="pug">
.gradua-plan-actions
  button.btn-secondary.actions-print(type="button" @click="printPlan") Salvar como PDF
  NuxtLink.btn-secondary(:to="editTo") Editar o que cursei
  button.btn-primary(v-if="!naming && !saved" type="button" @click="startNaming")
    Bookmark.size-4
    span Salvar plano
  form.actions-name(v-if="naming" @submit.prevent="submit")
    input.actions-input(ref="input" v-model="name" type="text" aria-label="Nome do plano" maxlength="60")
    button.btn-primary(type="submit") Salvar
  span.actions-saved(v-if="saved")
    | Salvo ✓
    NuxtLink.actions-link(to="/plans") Ver meus planos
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
