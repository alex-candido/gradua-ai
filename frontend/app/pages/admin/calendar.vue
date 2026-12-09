<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: 'admin' })
useHead({ title: 'Calendário · Admin' })
const { institutions, institution, terms, form, canManage, error, create, save, remove } = await useAdminCalendar()
</script>

<template lang="pug">
.gradua-admin-page.space-y-4
  h1.admin-title Calendário
  p.admin-lead Períodos letivos de cada instituição: o planejador usa para saber em que semestre o aluno está.
  .admin-toolbar
    select.field.admin-input(v-model="institution" aria-label="Instituição")
      option(v-for="item in institutions" :key="item.slug" :value="item.slug") {{ item.acronym }} · {{ item.name }}
  form.admin-toolbar(v-if="canManage" @submit.prevent="create")
    input.field.admin-input.w-28(v-model="form.code" required placeholder="2027.1" aria-label="Período")
    input.field.admin-input(v-model="form.startsOn" type="date" required aria-label="Início")
    input.field.admin-input(v-model="form.endsOn" type="date" required aria-label="Fim")
    button.btn-primary(type="submit") Cadastrar
  p.admin-error(v-if="error") {{ error }}
  .admin-table-wrap
    table.admin-table
      thead
        tr
          th Período
          th Início
          th Fim
          th(v-if="canManage") Ações
      tbody
        tr(v-if="!terms?.length")
          td.admin-muted(colspan="4") Nenhum período cadastrado.
        tr(v-for="term in terms" :key="term.id")
          td {{ term.code }}
          td
            input.field.admin-input(v-if="canManage" v-model="term.startsOn" type="date" :aria-label="`Início de ${term.code}`")
            span(v-else) {{ term.startsOn }}
          td
            input.field.admin-input(v-if="canManage" v-model="term.endsOn" type="date" :aria-label="`Fim de ${term.code}`")
            span(v-else) {{ term.endsOn }}
          td(v-if="canManage")
            .admin-actions
              button.admin-button(type="button" @click="save(term)") Salvar
              button.admin-button(type="button" @click="remove(term)") Apagar
</template>
