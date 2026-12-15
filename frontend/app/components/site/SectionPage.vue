<script setup lang="ts">
const props = defineProps<{ section: string, title: string, highlight?: string, lead?: string, draft?: boolean }>()
const route = useRoute()
const group = computed(() => sections.find(s => s.key === props.section)!)
useSeoMeta({ title: () => `${props.title} · Gradua Aí`, description: () => props.lead })
const parts = computed(() => {
  if (!props.highlight || !props.title.includes(props.highlight)) return [props.title, '', '']
  const [before, after] = props.title.split(props.highlight)
  return [before, props.highlight, after]
})
</script>

<template lang="pug">
.gradua-site-section-page
  header.section-hero
    SiteContainer
      .section-hero-inner
        SiteBreadcrumb(:items="[{ label: 'Início', to: '/' }, { label: group.title, to: group.links[0]!.to }, { label: title }]")
        p.section-eyebrow {{ group.title }}
        h1.section-title
          | {{ parts[0] }}
          em(v-if="parts[1]") {{ parts[1] }}
          | {{ parts[2] }}
        p.section-lead(v-if="lead") {{ lead }}
      nav.section-tabs(:aria-label="group.title")
        NuxtLink.section-tab(
          v-for="link in group.links" :key="link.to" :to="link.to"
          :class="{ 'is-active': route.path === link.to }") {{ link.label }}
  .section-main
    SiteContainer(v-if="draft")
      p.section-draft Texto em revisão: pode mudar antes do lançamento.
    slot
  section.section-cta
    SiteContainer
      .section-cta-inner
        div
          p.section-cta-title Pronto para ver quanto falta?
          p.section-cta-text Escolha seu curso e receba um plano até a formatura. Grátis e sem login.
        NuxtLink.section-cta-button(to="/") Buscar meu curso
</template>

<style>
.gradua-site-section-page {
  .section-hero { @apply border-b border-line bg-white; }
  .section-hero-inner { @apply space-y-2 py-8 sm:py-10; }
  .section-eyebrow { @apply pt-4 text-sm font-semibold uppercase tracking-wider text-brand; }
  .section-title {
    @apply max-w-3xl font-display text-3xl font-bold tracking-tight sm:text-4xl;
    em { @apply not-italic text-brand; }
  }
  .section-lead { @apply max-w-2xl pt-1 text-muted-foreground; }
  .section-tabs { @apply -mb-px flex gap-6 overflow-x-auto; }
  .section-tab {
    @apply shrink-0 border-b-2 border-transparent pb-3 text-sm font-medium text-muted-foreground hover:text-ink;
    &.is-active { @apply border-brand font-semibold text-ink; }
  }

  .section-draft { @apply badge mt-8; }

  .section-band { @apply py-10 sm:py-12; }
  .section-band.is-white { @apply border-y border-line bg-white; }
  .section-band.is-dark { @apply border-y border-line bg-brand-soft/60; }
  .section-band-lines { @apply hidden; }
  .section-band-inner { @apply relative; }
  .section-band-stack { @apply max-w-5xl space-y-12; }
  .section-split { @apply grid items-center gap-10 lg:grid-cols-2; }

  .section-block { @apply space-y-4; }
  .section-block + .section-block { @apply mt-12; }
  .section-kicker { @apply text-xs font-semibold uppercase tracking-wider text-brand; }
  .section-h2 {
    @apply max-w-3xl font-display text-2xl font-bold tracking-tight;
    em { @apply not-italic text-brand; }
  }
  .section-text { @apply max-w-2xl space-y-3 leading-relaxed text-muted-foreground; }
  .section-text a, .section-link { @apply font-semibold text-brand hover:underline; }

  .section-cards { @apply grid gap-4 sm:grid-cols-2 lg:grid-cols-3; }
  .section-cards.is-two { @apply lg:grid-cols-2; }
  .section-card {
    @apply card flex flex-col gap-2 p-5;
    svg { @apply size-9 rounded-lg bg-brand-soft p-2 text-brand; }
    h3 { @apply pt-1 font-semibold; }
    p { @apply text-sm leading-relaxed text-muted-foreground; }
    &.is-accent svg { @apply bg-highlight-soft text-highlight; }
    &.is-success svg { @apply bg-success-soft text-success; }
  }
  .section-audience {
    @apply card flex flex-col justify-between gap-5 p-5 transition hover:border-brand/40 hover:shadow-sm;
    h3 { @apply font-display text-lg font-bold; }
    p { @apply mt-1 text-sm text-muted-foreground; }
    span { @apply flex items-center gap-1 text-sm font-semibold text-brand; }
  }

  .section-stats { @apply grid grid-cols-2 gap-4 lg:grid-cols-4; }
  .section-stat {
    @apply card p-5;
    strong { @apply block font-display text-3xl font-bold text-brand; }
    span { @apply text-sm text-muted-foreground; }
  }

  .section-steps { @apply grid gap-4 lg:grid-cols-3; }
  .section-step {
    @apply card p-5;
    &::before {
      content: attr(data-step);
      @apply mb-3 flex size-8 items-center justify-center rounded-full bg-brand-soft font-display text-sm font-bold text-brand;
    }
    h3 { @apply font-semibold; }
    p { @apply mt-1 text-sm leading-relaxed text-muted-foreground; }
  }

  .section-callout {
    @apply flex gap-3 rounded-xl border border-highlight/40 bg-highlight-soft p-4 text-sm leading-relaxed;
    svg { @apply size-5 shrink-0 text-highlight; }
  }
  .section-summary {
    @apply card divide-y divide-line;
    li { @apply flex items-start gap-3 p-4 text-sm; }
    svg { @apply mt-0.5 size-5 shrink-0 text-success; }
    strong { @apply block text-ink; }
    span { @apply text-muted-foreground; }
  }

  .section-cta { @apply border-t border-line bg-white; }
  .section-cta-inner { @apply flex flex-col items-start justify-between gap-4 py-10 sm:flex-row sm:items-center; }
  .section-cta-title { @apply font-display text-xl font-bold; }
  .section-cta-text { @apply text-sm text-muted-foreground; }
  .section-cta-button { @apply btn-primary h-11 px-6; }
}
</style>
