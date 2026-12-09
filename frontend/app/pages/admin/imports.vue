<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: 'admin' })
useHead({ title: 'Importações · Admin' })
const { data, version, canImport, busy, error, start } = await useAdminImports()
</script>

<template lang="pug">
.gradua-admin-page.space-y-4
  h1.admin-title Importações
  p.admin-lead A próxima subida volta para a versão da variável GRADUA_DATA_VERSION, se ela for diferente.
  form.admin-toolbar(v-if="canImport" @submit.prevent="start")
    input.field.admin-input(v-model="version" required maxlength="80" placeholder="Tag ou commit (ex.: 9deb072)" aria-label="Versão")
    button.btn-primary(type="submit" :disabled="busy") {{ busy ? 'Importando…' : 'Importar' }}
  p.admin-error(v-if="error") {{ error }}
  .admin-table-wrap(v-if="data")
    table.admin-table
      thead
        tr
          th Versão
          th Quando
          th Situação
          th Cursos
          th Cadeiras
      tbody
        tr(v-for="item in data" :key="item.id")
          td {{ item.version }}
          td {{ formatDate(item.importedAt) }}
          td
            span.admin-tag(:class="{ 'is-ok': item.status === 'COMPLETED', 'is-bad': item.status === 'FAILED' }") {{ importStatusLabels[item.status] }}
            .admin-muted(v-if="item.message") {{ item.message }}
          td {{ item.courses }}
          td {{ item.components }}
</template>
