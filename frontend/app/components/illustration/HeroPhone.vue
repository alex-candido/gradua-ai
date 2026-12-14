<script setup lang="ts">
import { Check, GraduationCap } from '@lucide/vue'
</script>

<template lang="pug">
.gradua-illustration-hero-phone(aria-hidden="true")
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
.gradua-illustration-hero-phone {
  @apply relative mx-auto w-full max-w-sm;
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
  .hero-float { @apply absolute hidden xl:flex items-center gap-3 rounded-2xl border bg-card/95 p-3 pr-4 shadow-xl backdrop-blur; animation: hero-float 6s ease-in-out infinite; }
  .hero-float-top { @apply top-16 -left-32; }
  .hero-float-bottom { @apply -right-32 bottom-28; animation-delay: -3s; }
  .hero-float-icon {
    @apply grid size-9 place-items-center rounded-xl font-heading text-sm font-bold [&_svg]:size-4;
    &.is-success { @apply bg-success-soft text-success; }
    &.is-highlight { @apply bg-highlight-soft text-highlight; }
  }
  .hero-float-title { @apply text-sm font-semibold; }
  .hero-float-sub { @apply text-xs text-muted-foreground; }
}

@media (max-width: 1023px) {
  .gradua-illustration-hero-phone {
    .hero-phone { @apply w-64; }
    .hero-phone-screen { @apply h-[31.5rem] gap-3; }
    .phone-ring { @apply size-28; }
  }
}

@keyframes hero-float { 50% { transform: translateY(-8px); } }
@media (prefers-reduced-motion: reduce) { .gradua-illustration-hero-phone .hero-float { animation: none; } }
</style>
