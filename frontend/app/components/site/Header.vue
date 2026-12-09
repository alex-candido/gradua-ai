<script setup lang="ts">
</script>

<template lang="pug">
header.gradua-site-header
  SiteContainer
    .site-header-bar
      NuxtLink(to="/" aria-label="Gradua Aí, página inicial")
        SiteLogo
      nav.site-header-nav(aria-label="Principal")
        NuxtLink.site-header-link(:to="{ path: '/', hash: '#como-funciona' }") Sobre
</template>

<style>
.gradua-site-header {
  @apply border-b border-line bg-white;
  .site-header-bar { @apply flex h-16 items-center justify-between; }
  .site-header-nav { @apply flex items-center gap-1 text-sm font-medium; }
  .site-header-link { @apply inline-flex items-center gap-1.5 rounded-lg px-3 py-2 text-muted hover:bg-canvas hover:text-ink; }
  .site-header-icon { @apply h-4 w-4; }
}
</style>
