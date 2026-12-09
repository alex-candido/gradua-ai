<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: 'admin' })
useHead({ title: 'Admin · Gradua Aí' })
const { data } = await useAdminDashboard()
</script>

<template lang="pug">
.gradua-admin-page
  h1.admin-title Painel
  .admin-stats(v-if="data")
    .admin-stat
      strong {{ data.users }}
      span contas
    .admin-stat
      strong {{ data.students }}
      span alunos
    .admin-stat
      strong {{ data.admins }}
      span admins
    .admin-stat
      strong {{ data.courses }}
      span cursos no catálogo
  p.admin-lead(v-if="data?.catalog") Catálogo na versão #[strong {{ data.catalog.version }}], importada em {{ formatDate(data.catalog.importedAt) }}.
</template>
