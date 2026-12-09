<script setup lang="ts">
import { X } from '@lucide/vue'

const latest = updates[0]!
// guardado no navegador (localStorage), como os planos: o site não usa cookies
const KEY = 'gradua.update-seen'
const visible = ref(false)
onMounted(() => { visible.value = localStorage.getItem(KEY) !== latest.id })
function dismiss() {
  localStorage.setItem(KEY, latest.id)
  visible.value = false
}
</script>

<template lang="pug">
.gradua-site-update-bar(v-if="visible")
  SiteContainer
    .update-bar-inner
      NuxtLink.update-bar-link(to="/institutional/updates")
        span.update-bar-badge Novo
        span.update-bar-text {{ latest.title }}
        span.update-bar-more Ver novidades →
      button.update-bar-close(type="button" aria-label="Fechar aviso" @click="dismiss")
        X.size-4
</template>

<style>
.gradua-site-update-bar {
  @apply border-b border-brand/20 bg-brand text-sm text-white;
  .update-bar-inner { @apply flex items-center justify-between gap-3 py-2; }
  .update-bar-link { @apply flex min-w-0 items-center gap-2 hover:underline; }
  .update-bar-badge { @apply shrink-0 rounded-full bg-accent px-2 py-0.5 text-xs font-semibold text-ink; }
  .update-bar-text { @apply truncate font-medium; }
  .update-bar-more { @apply hidden shrink-0 text-white/75 sm:inline; }
  .update-bar-close { @apply shrink-0 rounded p-1 text-white/70 hover:bg-white/10 hover:text-white; }
}
</style>
