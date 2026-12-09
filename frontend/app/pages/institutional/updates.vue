<script setup lang="ts">
const format = (iso: string) => new Date(`${iso}T12:00:00`).toLocaleDateString('pt-BR', { day: '2-digit', month: 'long', year: 'numeric' })
</script>

<template lang="pug">
SiteSectionPage(section="institutional" title="Novidades" lead="O que mudou no Gradua Aí: dados novos, ferramentas e melhorias.")
  section.section-band
    SiteContainer.section-band-stack
      ol.updates-list
        li.updates-item(v-for="u in updates" :key="u.id")
          time.updates-date(:datetime="u.date") {{ format(u.date) }}
          .updates-card
            span.updates-kind(:class="`is-${u.kind}`") {{ updateKinds[u.kind] }}
            h2.updates-title {{ u.title }}
            p.updates-text {{ u.text }}
            NuxtLink.updates-link(v-if="u.to" :to="u.to") Saiba mais →
</template>

<style>
.gradua-site-section-page {
  .updates-list { @apply relative space-y-6 border-l-2 border-line pl-6; }
  .updates-item { @apply relative; }
  .updates-item::before { content: ''; @apply absolute -left-[1.95rem] top-1.5 size-3 rounded-full bg-brand ring-4 ring-canvas; }
  .updates-date { @apply text-xs font-semibold uppercase tracking-wide text-muted-foreground; }
  .updates-card { @apply card mt-2 space-y-1.5 p-5; }
  .updates-kind {
    @apply badge;
    &.is-data { @apply bg-success-soft text-success; }
    &.is-tool { @apply bg-brand-soft text-brand; }
    &.is-improvement { @apply bg-highlight-soft text-ink; }
  }
  .updates-title { @apply pt-1 font-display text-lg font-bold; }
  .updates-text { @apply text-sm leading-relaxed text-muted-foreground; }
  .updates-link { @apply inline-block pt-1 text-sm font-semibold text-brand hover:underline; }
}
</style>
