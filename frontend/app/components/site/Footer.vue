<script setup lang="ts">
import { ArrowRight } from '@lucide/vue'

const year = new Date().getFullYear()
</script>

<template lang="pug">
footer.gradua-site-footer
  SiteContainer
    .site-footer-grid
      .site-footer-brand
        SiteLogo
        p.site-footer-text Quanto falta, o que dá para cursar agora e um plano até a formatura.
        Button.site-footer-cta(size="sm" as-child)
          NuxtLink(to="/app/start")
            | Começar meu plano
            ArrowRight(data-icon="inline-end")
      nav.site-footer-column(v-for="s in sections" :key="s.key" :aria-label="s.title")
        p.site-footer-title {{ s.title }}
        ul.site-footer-links
          li(v-for="link in s.links" :key="link.to")
            NuxtLink.site-footer-link(:to="link.to") {{ link.label }}
    .site-footer-bottom
      p © {{ year }} Gradua Aí
      p Dados públicos do SIGAA e dos PPCs · nasceu na UFC
  p.site-footer-wordmark(aria-hidden="true") Gradua Aí
</template>

<style>
.gradua-site-footer {
  @apply relative overflow-hidden border-t bg-card pt-16 text-sm text-muted-foreground;
  .site-footer-grid { @apply grid gap-10 sm:grid-cols-3 lg:grid-cols-[2fr_repeat(3,1fr)]; }
  .site-footer-brand { @apply flex flex-col items-start gap-4 sm:col-span-3 lg:col-span-1; }
  .site-footer-text { @apply max-w-xs text-pretty; }
  .site-footer-cta { @apply rounded-full; }
  .site-footer-title { @apply mb-4 font-heading font-semibold text-foreground; }
  .site-footer-links { @apply space-y-3; }
  .site-footer-link { @apply transition hover:text-primary; }
  .site-footer-bottom { @apply mt-14 flex flex-col gap-2 border-t pt-6 text-xs sm:flex-row sm:justify-between; }
  .site-footer-wordmark {
    @apply pointer-events-none -mb-[0.22em] mt-6 text-center font-heading leading-none font-bold tracking-tighter whitespace-nowrap select-none;
    font-size: clamp(4rem, 17vw, 13rem);
    background: linear-gradient(to bottom, color-mix(in oklab, var(--primary) 14%, transparent), transparent 85%);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }
}
</style>
