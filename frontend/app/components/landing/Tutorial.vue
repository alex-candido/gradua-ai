<script setup lang="ts">
import { CalendarCheck, ListChecks, Search } from '@lucide/vue'

const steps = [
  { icon: Search, title: 'Escolha o seu curso', text: 'Busque a universidade e o curso. A estrutura curricular oficial já vem pronta.' },
  { icon: ListChecks, title: 'Marque o que já cursou', text: 'Toque nas cadeiras feitas. O Gradua Aí libera o que os pré-requisitos permitem.' },
  { icon: CalendarCheck, title: 'Veja o caminho até a formatura', text: 'Um plano semestre a semestre, que se ajusta quando algo muda.' },
]
const { active, paused, progress, select } = useTutorial(steps.length)
</script>

<template lang="pug">
section#como-funciona.gradua-landing-tutorial
  SiteContainer
    .tutorial-head
      p.tutorial-kicker Como funciona
      h2.tutorial-title Do curso escolhido ao plano pronto, em três passos
    .tutorial-layout(@mouseenter="paused = true" @mouseleave="paused = false")
      ol.tutorial-steps
        li(v-for="(step, i) in steps" :key="step.title")
          button.tutorial-step(type="button" :class="{ 'is-active': i === active }" :aria-current="i === active" @click="select(i)")
            span.tutorial-step-icon
              component(:is="step.icon")
            span.tutorial-step-body
              span.tutorial-step-title {{ i + 1 }}. {{ step.title }}
              span.tutorial-step-text {{ step.text }}
            span.tutorial-step-bar(v-if="i === active" :style="{ width: `${progress}%` }")

      .tutorial-stage(aria-hidden="true")
        IllustrationTutorialScreen(:step="active")
</template>

<style>
.gradua-landing-tutorial {
  @apply py-20 md:py-28;
  .tutorial-head { @apply max-w-2xl; }
  .tutorial-kicker { @apply text-sm font-semibold tracking-wide text-highlight uppercase; }
  .tutorial-title { @apply mt-2 font-heading text-3xl font-bold tracking-tight text-balance sm:text-4xl; }
  .tutorial-layout { @apply mt-12 grid items-center gap-8 lg:grid-cols-[0.9fr_1.1fr]; }
  .tutorial-steps { @apply space-y-3; }
  .tutorial-step {
    @apply relative flex w-full gap-4 overflow-hidden rounded-2xl border border-transparent p-5 text-left transition;
    &:hover { @apply bg-card; }
    &.is-active { @apply border-border bg-card shadow-lg shadow-primary/5; }
    &:focus-visible { @apply ring-4 ring-ring/20 outline-none; }
  }
  .tutorial-step-icon {
    @apply grid size-10 shrink-0 place-items-center rounded-xl bg-secondary text-primary transition [&_svg]:size-5;
    .is-active & { @apply bg-primary text-primary-foreground; }
  }
  .tutorial-step-body { @apply flex flex-col gap-1; }
  .tutorial-step-title { @apply font-heading font-bold; }
  .tutorial-step-text { @apply text-sm text-muted-foreground; }
  .tutorial-step-bar { @apply absolute bottom-0 left-0 h-0.5 bg-primary transition-[width] duration-100 ease-linear; }

  .tutorial-stage { @apply relative rounded-3xl bg-secondary p-4 sm:p-8; }
}
</style>
