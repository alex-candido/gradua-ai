<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'

defineProps<{ percent: number, alerts: number, planTo: RouteLocationRaw }>()
</script>

<template lang="pug">
.gradua-curricula-mobile-bar
  a.mobile-bar-summary(href="#progress-panel")
    span.mobile-bar-percent {{ percent }}%
    span.mobile-bar-alerts(v-if="alerts") {{ count(alerts, 'aviso', 'avisos') }}
  NuxtLink.btn-primary(:to="planTo") Ver meu plano
</template>

<style>
.gradua-curricula-mobile-bar {
  @apply fixed inset-x-0 bottom-0 z-20 flex items-center justify-between gap-3 border-t border-line bg-white px-4 py-3 shadow-lg lg:hidden;
  .mobile-bar-summary { @apply flex items-baseline gap-3; }
  .mobile-bar-percent { @apply font-display text-2xl font-bold text-brand; }
  .mobile-bar-alerts { @apply rounded-full bg-highlight-soft px-2 py-0.5 text-xs font-semibold; }
}
</style>
