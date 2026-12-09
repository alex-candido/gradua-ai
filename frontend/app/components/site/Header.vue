<script setup lang="ts">
import { ChevronDown } from '@lucide/vue'

const route = useRoute()
const { me, isAdmin, logout } = useAuth()
const menu = ref(false)

async function leave() {
  menu.value = false
  await logout()
  if (route.path.startsWith('/admin')) await navigateTo('/')
}
</script>

<template lang="pug">
header.gradua-site-header
  SiteContainer
    .site-header-bar
      NuxtLink(to="/" aria-label="Gradua Aí, página inicial")
        SiteLogo
      nav.site-header-nav(aria-label="Principal")
        NuxtLink.site-header-link(:to="{ path: '/', hash: '#como-funciona' }") Sobre
        NuxtLink.btn-primary(v-if="!me" :to="{ query: { ...route.query, auth: 'login' } }") Entrar
        .site-header-account(v-else)
          button.site-header-link(type="button" :aria-expanded="menu" @click="menu = !menu")
            | {{ me.name.split(' ')[0] }}
            ChevronDown.site-header-icon
          .site-header-menu(v-if="menu" @click="menu = false")
            NuxtLink.site-header-menu-item(:to="{ query: { ...route.query, settings: 'account' } }") Configurações
            NuxtLink.site-header-menu-item(v-if="isAdmin" to="/admin") Admin
            button.site-header-menu-item(type="button" @click.stop="leave") Sair
</template>

<style>
.gradua-site-header {
  @apply border-b border-line bg-white;
  .site-header-bar { @apply flex h-16 items-center justify-between; }
  .site-header-nav { @apply flex items-center gap-1 text-sm font-medium; }
  .site-header-link { @apply inline-flex items-center gap-1.5 rounded-lg px-3 py-2 text-muted-foreground hover:bg-canvas hover:text-ink; }
  .site-header-icon { @apply h-4 w-4; }
  .site-header-account { @apply relative; }
  .site-header-menu { @apply absolute right-0 z-40 mt-1 flex w-44 flex-col rounded-lg border border-line bg-white py-1 shadow-lg; }
  .site-header-menu-item { @apply px-3 py-2 text-left text-ink hover:bg-canvas; }
}
</style>
