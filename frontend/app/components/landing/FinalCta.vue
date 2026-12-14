<script setup lang="ts">
import { ArrowRight, Sparkles } from '@lucide/vue'
</script>

<template lang="pug">
section.gradua-landing-cta
  SiteContainer
    .cta-panel
      .cta-glow(aria-hidden="true")
      Badge.cta-pill(variant="outline")
        Sparkles
        | Leva poucos minutos, sem cadastro
      h2.cta-title Descubra quando você se forma
      p.cta-text Escolha o curso, marque o que já fez e saia com o plano pronto. Crie a conta só se quiser salvar.
      Button.cta-button(as-child)
        NuxtLink(to="/app/start")
          | Começar meu plano
          ArrowRight(data-icon="inline-end")
</template>

<style>
.gradua-landing-cta {
  @apply py-20 md:py-28;
  .cta-panel { @apply relative isolate flex flex-col items-center overflow-hidden rounded-[2rem] bg-primary px-6 py-16 text-center text-primary-foreground sm:py-20; }
  .cta-glow {
    @apply absolute inset-0 -z-10;
    background:
      radial-gradient(36rem 20rem at 15% 0%, color-mix(in oklab, var(--color-highlight) 45%, transparent), transparent 70%),
      radial-gradient(30rem 20rem at 100% 100%, color-mix(in oklab, white 18%, transparent), transparent 70%);
  }
  .cta-pill { @apply gap-1.5 rounded-full border-white/25 bg-white/10 px-3 py-1 text-xs text-primary-foreground [&_svg]:size-3.5 [&_svg]:text-highlight; }
  .cta-title { @apply mt-6 max-w-2xl font-heading text-3xl font-bold tracking-tight text-balance sm:text-5xl; }
  .cta-text { @apply mt-4 max-w-xl text-pretty text-primary-foreground/80; }
  .cta-button { @apply mt-8 bg-white text-primary hover:bg-white/90; }
}
</style>
