<template lang="pug">
section.gradua-home-hero
  SiteContainer
    .hero-inner
      p.hero-kicker Planejador de curso
      h1.hero-title Saiba quanto falta para você se formar
      p.hero-text Encontre sua instituição, escolha o curso, marque o que já cursou e receba um plano, semestre a semestre, até a formatura.
</template>

<style>
.gradua-home-hero {
  @apply border-b border-line bg-white;
  .hero-inner { @apply py-10 sm:py-12; }
  .hero-kicker { @apply text-sm font-semibold uppercase tracking-wider text-brand; }
  .hero-title { @apply mt-2 max-w-2xl font-display text-3xl font-bold tracking-tight sm:text-4xl; }
  .hero-text { @apply mt-3 max-w-xl text-muted-foreground; }
}
</style>
