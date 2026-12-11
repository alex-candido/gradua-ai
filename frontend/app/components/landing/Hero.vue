<script setup lang="ts">
import { ArrowRight, Check, GraduationCap, Search } from '@lucide/vue'
import { onClickOutside } from '@vueuse/core'
import type { InstitutionSummary } from '~/types/gradua'

const latestUpdate = updates[0]!
const props = defineProps<{ institutions: InstitutionSummary[] }>()
const { query, open, results, popular, go } = useLandingSearch(toRef(props, 'institutions'))
const box = useTemplateRef<HTMLElement>('box')
onClickOutside(box, () => { open.value = false })
</script>

<template lang="pug">
section.gradua-landing-hero
  .hero-backdrop(aria-hidden="true")
  SiteContainer.hero-layout
    .hero-copy
      NuxtLink.hero-eyebrow(to="/institutional/updates")
        span.hero-eyebrow-new Novo
        span.hero-eyebrow-text {{ latestUpdate.title }}
        ArrowRight.hero-eyebrow-arrow
      h1.hero-title
        | Saiba quanto falta e
        span.hero-title-accent  o caminho até a formatura.
      p.hero-lead
        | Escolha o seu curso, marque o que já cursou e receba um plano semestre a semestre,
        | respeitando pré-requisitos e o que a sua universidade oferece.

      .hero-search(ref="box")
        .hero-search-field
          Search.hero-search-icon
          input.hero-search-input(
            v-model="query" type="search" placeholder="Sua universidade ou curso"
            aria-label="Buscar universidade ou curso" autocomplete="off"
            @focus="open = true" @keydown.enter.prevent="go()" @keydown.esc="open = false")
          Button.hero-search-button(size="lg" @click="go()")
            | Buscar
            ArrowRight
        Transition(name="hero-pop")
          .hero-results(v-if="open")
            p.hero-results-label {{ query ? 'Universidades' : 'Mais buscadas' }}
            button.hero-result(v-for="i in results" :key="i.slug" type="button" @click="go(i.slug)")
              span.hero-result-mark {{ i.acronym.slice(0, 2) }}
              span.hero-result-text
                span.hero-result-name {{ i.acronym }} · {{ i.name }}
                span.hero-result-meta {{ i.city }}, {{ i.state }} · {{ i.courseCount }} cursos
            p.hero-results-empty(v-if="!results.length") Nenhuma universidade com esse nome ainda.

      .hero-popular
        span.hero-popular-label Mais buscadas:
        NuxtLink.hero-popular-chip(v-for="i in popular" :key="i.slug" :to="`/institutions/${i.slug}`") {{ i.acronym }}

      .hero-actions
        Button(size="lg" as-child)
          NuxtLink(to="/app/start") Começar meu plano
        Button(size="lg" variant="ghost" as-child)
          a(href="#como-funciona") Ver como funciona

    .hero-visual(aria-hidden="true")
      .hero-phone
        .hero-phone-notch
        .hero-phone-screen
          .phone-top
            GraduationCap.phone-top-icon
            div
              p.phone-top-title Engenharia de Computação
              p.phone-top-sub UFC · 6º semestre
          .phone-ring
            svg(viewBox="0 0 120 120")
              circle.phone-ring-track(cx="60" cy="60" r="50")
              circle.phone-ring-value(cx="60" cy="60" r="50" pathLength="100" stroke-dasharray="62 100")
            .phone-ring-label
              span.phone-ring-number 62%
              span.phone-ring-caption concluído
          .phone-forecast
            span Formatura prevista
            strong 2028.2
          .phone-term
            p.phone-term-title 2027.1 · próximo semestre
            .phone-chip.is-planned Cálculo III
            .phone-chip.is-planned Redes de Computadores
            .phone-chip.is-blocked Compiladores
          .phone-tabbar
            span.is-active Curso
            span Semana
      .hero-float.hero-float-top
        span.hero-float-icon.is-success
          Check
        div
          p.hero-float-title Cálculo II liberada
          p.hero-float-sub você já pode cursar
      .hero-float.hero-float-bottom
        span.hero-float-icon.is-highlight +3
        div
          p.hero-float-title Cadeiras em 2027.1
          p.hero-float-sub 26 h por semana
</template>

<style>
.gradua-landing-hero {
  @apply relative -mt-17 overflow-hidden pt-17;
  .hero-backdrop {
    @apply absolute inset-0 -z-10;
    background:
      radial-gradient(60rem 30rem at 85% -10%, color-mix(in oklab, var(--primary) 18%, transparent), transparent 70%),
      radial-gradient(40rem 24rem at -10% 110%, color-mix(in oklab, var(--color-highlight) 14%, transparent), transparent 70%);
    &::after {
      content: '';
      @apply absolute inset-0 opacity-60;
      background-image: linear-gradient(var(--border) 1px, transparent 1px), linear-gradient(90deg, var(--border) 1px, transparent 1px);
      background-size: 48px 48px;
      mask-image: radial-gradient(ellipse at 70% 30%, black, transparent 70%);
    }
  }
  .hero-layout { @apply grid items-center gap-12 py-16 md:py-24 lg:grid-cols-[1.15fr_1fr]; }
  .hero-copy { @apply flex flex-col items-start; }
  .hero-eyebrow {
    @apply inline-flex max-w-full items-center gap-2 rounded-full border bg-card/70 py-1 pr-3 pl-1 text-xs font-medium backdrop-blur transition hover:border-primary/40 hover:bg-card;
  }
  .hero-eyebrow-new { @apply shrink-0 rounded-full bg-highlight px-2 py-0.5 font-semibold text-white; }
  .hero-eyebrow-text { @apply truncate; }
  .hero-eyebrow-arrow { @apply size-3.5 shrink-0 text-muted-foreground; }
  .hero-title { @apply mt-5 font-heading text-4xl leading-[1.05] font-bold tracking-tight text-balance text-foreground sm:text-5xl lg:text-6xl; }
  .hero-title-accent { @apply text-primary; }
  .hero-lead { @apply mt-5 max-w-xl text-lg text-pretty text-muted-foreground; }

  .hero-search { @apply relative mt-8 w-full max-w-xl; }
  .hero-search-field {
    @apply flex items-center gap-2 rounded-2xl border bg-card p-2 pl-4 shadow-lg shadow-primary/5 transition;
    &:focus-within { @apply border-ring ring-4 ring-ring/15; }
  }
  .hero-search-icon { @apply size-5 shrink-0 text-muted-foreground; }
  .hero-search-input { @apply h-10 min-w-0 flex-1 bg-transparent text-base outline-none placeholder:text-muted-foreground; }
  .hero-search-button { @apply rounded-xl; }
  .hero-results { @apply absolute inset-x-0 top-full z-20 mt-2 overflow-hidden rounded-2xl border bg-popover p-1.5 shadow-xl; }
  .hero-results-label { @apply px-3 pt-2 pb-1 text-xs font-medium text-muted-foreground; }
  .hero-results-empty { @apply px-3 py-4 text-sm text-muted-foreground; }
  .hero-result { @apply flex w-full items-center gap-3 rounded-xl px-3 py-2 text-left transition hover:bg-accent; }
  .hero-result-mark { @apply grid size-9 shrink-0 place-items-center rounded-lg bg-secondary font-heading text-xs font-bold text-primary; }
  .hero-result-text { @apply flex min-w-0 flex-col; }
  .hero-result-name { @apply truncate text-sm font-medium; }
  .hero-result-meta { @apply text-xs text-muted-foreground; }
  .hero-pop-enter-active, .hero-pop-leave-active { @apply transition duration-150; }
  .hero-pop-enter-from, .hero-pop-leave-to { @apply -translate-y-1 opacity-0; }

  .hero-popular { @apply mt-4 flex flex-wrap items-center gap-2 text-sm; }
  .hero-popular-label { @apply text-muted-foreground; }
  .hero-popular-chip { @apply rounded-full border bg-card/80 px-3 py-0.5 font-medium transition hover:border-primary hover:text-primary; }
  .hero-actions { @apply mt-8 flex flex-wrap gap-3; }

  .hero-visual { @apply relative mx-auto hidden w-full max-w-sm lg:block; }
  .hero-phone { @apply relative mx-auto w-72 rounded-[2.75rem] border-[10px] border-foreground bg-foreground shadow-2xl shadow-primary/25; }
  .hero-phone-notch { @apply absolute top-2 left-1/2 z-10 h-5 w-24 -translate-x-1/2 rounded-full bg-foreground; }
  .hero-phone-screen { @apply flex h-[34rem] flex-col gap-4 overflow-hidden rounded-[2rem] bg-background px-4 pt-10 pb-3; }
  .phone-top { @apply flex items-center gap-2.5; }
  .phone-top-icon { @apply size-8 rounded-lg bg-primary p-1.5 text-primary-foreground; }
  .phone-top-title { @apply text-sm leading-tight font-semibold; }
  .phone-top-sub { @apply text-xs text-muted-foreground; }
  .phone-ring { @apply relative mx-auto size-36; }
  .phone-ring svg { @apply size-full -rotate-90; }
  .phone-ring-track { @apply fill-none stroke-secondary; stroke-width: 10; }
  .phone-ring-value { @apply fill-none stroke-primary; stroke-width: 10; stroke-linecap: round; }
  .phone-ring-label { @apply absolute inset-0 flex flex-col items-center justify-center; }
  .phone-ring-number { @apply font-heading text-3xl font-bold; }
  .phone-ring-caption { @apply text-xs text-muted-foreground; }
  .phone-forecast { @apply flex items-center justify-between rounded-xl bg-highlight-soft px-3 py-2 text-xs; strong { @apply font-heading text-base text-foreground; } }
  .phone-term { @apply space-y-1.5 rounded-xl border bg-card p-3; }
  .phone-term-title { @apply pb-1 text-xs font-semibold text-muted-foreground; }
  .phone-chip {
    @apply rounded-lg border-l-4 px-2.5 py-1.5 text-xs font-medium;
    &.is-planned { @apply border-primary bg-secondary; }
    &.is-blocked { @apply border-blocked bg-blocked-soft text-muted-foreground; }
  }
  .phone-tabbar { @apply mt-auto flex justify-around rounded-xl border bg-card py-2 text-xs text-muted-foreground; .is-active { @apply font-semibold text-primary; } }

  .hero-float { @apply absolute flex items-center gap-3 rounded-2xl border bg-card/95 p-3 pr-4 shadow-xl backdrop-blur; animation: hero-float 6s ease-in-out infinite; }
  .hero-float-top { @apply top-24 -left-14; }
  .hero-float-bottom { @apply -right-10 bottom-24; animation-delay: -3s; }
  .hero-float-icon {
    @apply grid size-9 place-items-center rounded-xl font-heading text-sm font-bold [&_svg]:size-4;
    &.is-success { @apply bg-success-soft text-success; }
    &.is-highlight { @apply bg-highlight-soft text-highlight; }
  }
  .hero-float-title { @apply text-sm font-semibold; }
  .hero-float-sub { @apply text-xs text-muted-foreground; }
}

@keyframes hero-float { 50% { transform: translateY(-8px); } }
@media (prefers-reduced-motion: reduce) { .gradua-landing-hero .hero-float { animation: none; } }
</style>
