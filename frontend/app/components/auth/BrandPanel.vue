<script setup lang="ts">
import { Check } from '@lucide/vue'

const perks = [
  'Seu plano salvo em qualquer aparelho',
  'A semana com aulas, provas e prazos',
  'Previsão de formatura sempre em dia',
]
</script>

<template lang="pug">
aside.gradua-auth-brand-panel
  svg.brand-panel-path(viewBox="0 0 32 32" aria-hidden="true")
    path(d="M5 26 C 13 26, 9 16, 16 16 S 20 6, 26 6" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round")
    circle(cx="5" cy="26" r="1.4" fill="currentColor")
    circle(cx="16" cy="16" r="1.4" fill="currentColor")
    circle.brand-panel-goal(cx="26" cy="6" r="2.4")
  p.brand-panel-kicker Gradua Aí
  p.brand-panel-title Do primeiro semestre à formatura, num plano só.
  ul.brand-panel-perks
    li.brand-panel-perk(v-for="perk in perks" :key="perk")
      Check
      span {{ perk }}
</template>

<style>
.gradua-auth-brand-panel {
  @apply relative flex flex-col justify-end gap-3 overflow-hidden bg-primary p-8 text-primary-foreground;
  .brand-panel-path { @apply absolute top-6 right-6 size-40 text-primary-foreground/30; }
  .brand-panel-goal { fill: var(--chart-2); }
  .brand-panel-kicker { @apply text-xs font-semibold tracking-widest uppercase text-primary-foreground/70; }
  .brand-panel-title { @apply font-heading text-2xl leading-tight font-semibold; }
  .brand-panel-perks { @apply mt-2 flex flex-col gap-2 text-sm text-primary-foreground/85; }
  .brand-panel-perk { @apply flex items-center gap-2; svg { @apply size-4 shrink-0 text-chart-2; } }
}
</style>
