<script setup lang="ts">
definePageMeta({ layout: false })
useSeoMeta({ title: 'Ilustrações · Gradua Aí', robots: 'noindex' })

const tutorialSteps = ['1. Escolher o curso', '2. Marcar o que já cursou', '3. Ver o caminho até a formatura']
const features = [
  { kind: 'plan', label: 'Plano até a formatura' },
  { kind: 'cycle', label: 'Ciclo do semestre' },
  { kind: 'week', label: 'Minha semana' },
  { kind: 'whatif', label: 'E se?' },
] as const
</script>

<template lang="pug">
.gradua-ui-illustrations
  header.illustrations-head
    SiteLogo
    div
      h1 Ilustrações
      p Todas as ilustrações do projeto, com onde cada uma aparece. Peças em #[code components/illustration].

  section.illustrations-section
    h2 Celular do hero
    p.illustrations-where Home, ao lado do título. Os cartões flutuantes só aparecem a partir de 1280 px.
    .illustrations-stage.is-hero
      IllustrationHeroPhone

  section.illustrations-section
    h2 Janela do tutorial
    p.illustrations-where Home, seção "Como funciona". Troca de passo sozinha.
    .illustrations-grid.is-three
      figure(v-for="(label, i) in tutorialSteps" :key="label")
        .illustrations-stage
          IllustrationTutorialScreen(:step="i")
        figcaption {{ label }}

  section.illustrations-section
    h2 Telas das vantagens
    p.illustrations-where Home, seção "O que você ganha".
    .illustrations-grid.is-two
      figure(v-for="f in features" :key="f.kind")
        .illustrations-stage
          IllustrationFeatureScreen(:kind="f.kind")
        figcaption {{ f.label }}

  section.illustrations-section
    h2 Painel da marca
    p.illustrations-where Janela de entrar e criar conta. No celular vira uma faixa no topo.
    .illustrations-grid.is-two
      figure
        AuthBrandPanel.illustrations-panel
        figcaption Computador

  section.illustrations-section
    h2 Logo
    p.illustrations-where Cabeçalho, rodapé e janelas.
    .illustrations-stage.is-logo
      SiteLogo
</template>

<style>
.gradua-ui-illustrations {
  @apply mx-auto min-h-dvh max-w-6xl px-6 py-10;
  .illustrations-head {
    @apply mb-12 flex flex-col gap-4;
    h1 { @apply font-heading text-3xl font-bold tracking-tight; }
    p { @apply text-muted-foreground; }
    code { @apply rounded bg-muted px-1.5 py-0.5 text-sm; }
  }
  .illustrations-section {
    @apply mb-16;
    h2 { @apply font-heading text-xl font-semibold; }
  }
  .illustrations-where { @apply mt-1 mb-5 text-sm text-muted-foreground; }
  .illustrations-grid { @apply grid gap-6; &.is-two { @apply md:grid-cols-2; } &.is-three { @apply lg:grid-cols-3; } }
  figure { @apply flex flex-col gap-2; }
  figcaption { @apply text-sm font-medium text-muted-foreground; }
  .illustrations-stage {
    @apply relative rounded-3xl bg-secondary p-4 sm:p-6;
    &.is-hero { @apply overflow-hidden py-12; }
    &.is-logo { @apply flex justify-center bg-card py-10; }
  }
  .illustrations-panel { @apply min-h-80 rounded-3xl; }
}
</style>
