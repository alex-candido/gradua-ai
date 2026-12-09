<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: 'admin', superuser: true })
useHead({ title: 'Auditoria · Admin' })
const { page, data, details } = await useAdminAudit()
</script>

<template lang="pug">
.gradua-admin-page.space-y-4
  h1.admin-title Auditoria
  p.admin-lead O que admins e superusers fizeram, do mais recente para o mais antigo.
  .admin-table-wrap(v-if="data")
    table.admin-table
      thead
        tr
          th Quando
          th Quem
          th Ação
          th Alvo
      tbody
        tr(v-if="!data.content.length")
          td.admin-muted(colspan="4") Nada registrado ainda.
        tr(v-for="entry in data.content" :key="entry.id")
          td {{ formatDate(entry.createdAt) }}
          td {{ entry.userEmail }}
          td
            code {{ entry.action }}
            .admin-muted(v-if="entry.details") {{ details(entry) }}
          td {{ entry.target ?? '—' }}
  .admin-pager(v-if="data && data.totalPages > 1")
    button.admin-button(type="button" :disabled="page === 0" @click="page--") Anterior
    span Página {{ page + 1 }} de {{ data.totalPages }}
    button.admin-button(type="button" :disabled="page + 1 >= data.totalPages" @click="page++") Próxima
</template>
