<template lang="pug">
footer.gradua-site-footer
  SiteContainer
    .site-footer-grid
      .site-footer-brand
        SiteLogo
        p.site-footer-text Quanto falta, o que dá para cursar agora e um plano até a formatura.
      nav.site-footer-column(v-for="s in sections" :key="s.key" :aria-label="s.title")
        p.site-footer-title {{ s.title }}
        ul.site-footer-links
          li(v-for="link in s.links" :key="link.to")
            NuxtLink.site-footer-link(:to="link.to") {{ link.label }}
    p.site-footer-notes Dados públicos das estruturas curriculares (SIGAA) e dos PPCs · Nasceu do Integra Universidade, trabalho final de POO (SMD0017) · UFC
</template>

<style>
.gradua-site-footer {
  @apply border-t border-line bg-white py-10 text-sm text-muted-foreground;
  .site-footer-grid { @apply grid gap-8 sm:grid-cols-2 lg:grid-cols-[1.5fr_repeat(4,1fr)]; }
  .site-footer-text { @apply mt-2 max-w-xs; }
  .site-footer-title { @apply mb-2 font-semibold text-ink; }
  .site-footer-links { @apply space-y-1.5; }
  .site-footer-link { @apply hover:text-ink hover:underline; }
  .site-footer-notes { @apply mt-8 border-t border-line pt-4 text-xs; }
}
</style>
