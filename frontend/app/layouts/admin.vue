<script setup lang="ts">
const { links } = useAdminNav()
</script>

<template lang="pug">
.flex.min-h-screen.flex-col
  SiteHeader
  .gradua-admin-layout
    aside.admin-layout-aside
      p.admin-layout-kicker Admin
      nav.admin-layout-nav(aria-label="Admin")
        NuxtLink.admin-layout-link(v-for="link in links" :key="link.to" :to="link.to" exact-active-class="is-active") {{ link.label }}
    main.admin-layout-main
      slot
  AuthModal
  SettingsModal
</template>

<style>
.gradua-admin-layout {
  @apply mx-auto flex w-full max-w-7xl flex-1 flex-col gap-6 px-4 py-6 md:flex-row;
  .admin-layout-aside { @apply md:w-48 md:shrink-0; }
  .admin-layout-kicker { @apply mb-2 text-xs font-semibold uppercase tracking-wide text-muted-foreground; }
  .admin-layout-nav { @apply flex gap-1 overflow-x-auto md:flex-col; }
  .admin-layout-link { @apply whitespace-nowrap rounded-lg px-3 py-2 text-sm font-medium text-muted-foreground hover:bg-canvas hover:text-ink; }
  .admin-layout-link.is-active { @apply bg-brand-soft text-brand; }
  .admin-layout-main { @apply min-w-0 flex-1 space-y-4; }
}

.gradua-admin-page {
  .admin-title { @apply font-display text-2xl font-bold text-ink; }
  .admin-lead { @apply text-sm text-muted-foreground; }
  .admin-stats { @apply grid grid-cols-2 gap-3 md:grid-cols-4; }
  .admin-stat { @apply card flex flex-col gap-1; }
  .admin-stat strong { @apply font-display text-2xl text-ink; }
  .admin-stat span { @apply text-sm text-muted-foreground; }
  .admin-toolbar { @apply flex flex-wrap items-end gap-2; }
  .admin-input { @apply h-9; }
  .admin-table-wrap { @apply overflow-x-auto rounded-xl border border-line bg-white; }
  .admin-table { @apply w-full text-left text-sm; }
  .admin-table th { @apply border-b border-line bg-canvas px-3 py-2 font-semibold text-muted-foreground; }
  .admin-table td { @apply border-b border-line px-3 py-2 align-top text-ink; }
  .admin-table tr:last-child td { @apply border-b-0; }
  .admin-muted { @apply text-xs text-muted-foreground; }
  .admin-actions { @apply flex flex-wrap gap-1; }
  .admin-button { @apply btn-secondary px-2.5 py-1 text-xs; }
  .admin-error { @apply rounded-lg bg-highlight-soft px-3 py-2 text-sm text-ink; }
  .admin-pager { @apply flex items-center gap-2 text-sm text-muted-foreground; }
  .admin-tag { @apply badge bg-canvas text-muted-foreground; }
  .admin-tag.is-ok { @apply bg-success-soft text-ink; }
  .admin-tag.is-bad { @apply bg-highlight-soft text-ink; }
}
</style>
