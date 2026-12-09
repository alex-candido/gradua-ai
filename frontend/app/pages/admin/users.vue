<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: 'admin' })
useHead({ title: 'Usuários · Admin' })
const { q, page, data, error, isSuperuser, isAdmin, canManage, roles, toggleAdmin, toggleEnabled } = await useAdminUsers()
</script>

<template lang="pug">
.gradua-admin-page.space-y-4
  h1.admin-title Usuários
  .admin-toolbar
    input.field.admin-input(v-model="q" type="search" placeholder="Buscar por nome ou e-mail" aria-label="Buscar usuários")
  p.admin-error(v-if="error") {{ error }}
  .admin-table-wrap(v-if="data")
    table.admin-table
      thead
        tr
          th Pessoa
          th Papéis
          th Situação
          th Último acesso
          th(v-if="isSuperuser") Ações
      tbody
        tr(v-for="user in data.content" :key="user.publicId")
          td
            | {{ user.name }}
            .admin-muted {{ user.email }}
          td {{ roles(user) }}
          td
            span.admin-tag(:class="user.enabled ? 'is-ok' : 'is-bad'") {{ user.enabled ? 'ativa' : 'bloqueada' }}
            .admin-muted(v-if="!user.emailVerified") e-mail não confirmado
          td {{ formatDate(user.lastLoginAt) }}
          td(v-if="isSuperuser")
            .admin-actions(v-if="canManage(user)")
              button.admin-button(type="button" @click="toggleAdmin(user)") {{ isAdmin(user) ? 'Tirar admin' : 'Dar admin' }}
              button.admin-button(type="button" @click="toggleEnabled(user)")
                | {{ user.enabled ? 'Bloquear' : 'Ativar' }}
  .admin-pager(v-if="data && data.totalPages > 1")
    button.admin-button(type="button" :disabled="page === 0" @click="page--") Anterior
    span Página {{ page + 1 }} de {{ data.totalPages }} · {{ data.totalElements }} contas
    button.admin-button(type="button" :disabled="page + 1 >= data.totalPages" @click="page++") Próxima
</template>
