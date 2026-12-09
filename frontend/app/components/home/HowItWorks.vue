<script setup lang="ts">
import { Landmark, ListChecks, Route } from '@lucide/vue'

const steps = [
  { icon: Landmark, title: '1. Encontre seu curso', text: 'Busque a instituição e escolha o curso e a estrutura curricular em que você está.' },
  { icon: ListChecks, title: '2. Marque o que já cursou', text: 'Semestre a semestre, sem precisar de login: o app avisa se algo não bate.' },
  { icon: Route, title: '3. Receba seu plano', text: 'Veja quanto falta, o que pode cursar agora e um plano até a formatura.' },
]
</script>

<template lang="pug">
ol.gradua-home-how-it-works
  li.how-it-works-step(v-for="step in steps" :key="step.title")
    span.how-it-works-icon
      component.size-5(:is="step.icon")
    p.how-it-works-title {{ step.title }}
    p.how-it-works-text {{ step.text }}
</template>

<style>
.gradua-home-how-it-works {
  @apply grid gap-4 sm:grid-cols-3;
  .how-it-works-step { @apply card; }
  .how-it-works-icon { @apply flex size-10 items-center justify-center rounded-lg bg-brand-soft text-brand; }
  .how-it-works-title { @apply mt-4 font-semibold; }
  .how-it-works-text { @apply mt-1 text-sm text-muted-foreground; }
}
</style>
