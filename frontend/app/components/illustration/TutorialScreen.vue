<script setup lang="ts">
import { Check, Search } from '@lucide/vue'

defineProps<{ step: number }>()
const done = ['Cálculo I', 'Fundamentos de Programação', 'Álgebra Linear', 'Matemática Discreta', 'Física I']
const pending = ['Cálculo II', 'Estruturas de Dados', 'Física II']
const terms = [
  { name: '2026.2', items: ['Cálculo II', 'Estruturas de Dados', 'Física II'] },
  { name: '2027.1', items: ['Cálculo III', 'Redes', 'Banco de Dados'] },
  { name: '2027.2', items: ['Compiladores', 'Sistemas Operacionais'] },
]
</script>

<template lang="pug">
.gradua-illustration-tutorial-screen(aria-hidden="true")
  .tutorial-window
    .tutorial-window-bar
      span
      span
      span
      p.tutorial-window-url gradua.ai/app
    Transition(name="tutorial-screen" mode="out-in")
      .tutorial-screen(v-if="step === 0" key="0")
        .screen-search
          Search
          span Engenharia de Comp
          span.screen-caret
        .screen-course.is-selected
          span.screen-mark UFC
          div
            p.screen-strong Engenharia de Computação
            p.screen-muted Pici · Bacharelado · Integral · 10 semestres
          Check.screen-check
        .screen-course
          span.screen-mark UFC
          div
            p.screen-strong Ciência da Computação
            p.screen-muted Pici · Bacharelado · Integral · 8 semestres
        .screen-course
          span.screen-mark UECE
          div
            p.screen-strong Ciência da Computação
            p.screen-muted Itaperi · Bacharelado · Integral · 8 semestres

      .tutorial-screen(v-else-if="step === 1" key="1")
        p.screen-label 1º e 2º semestres
        .screen-chips
          span.screen-chip.is-done(v-for="c in done" :key="c")
            Check
            | {{ c }}
          span.screen-chip(v-for="c in pending" :key="c") {{ c }}
        .screen-note
          span.screen-note-dot
          | 3 cadeiras liberadas para o próximo semestre

      .tutorial-screen(v-else key="2")
        .screen-forecast
          div
            p.screen-muted Formatura prevista
            p.screen-big 2028.2
          .screen-progress
            .screen-progress-bar
            span 62% do curso
        .screen-terms
          .screen-term(v-for="t in terms" :key="t.name")
            p.screen-term-name {{ t.name }}
            span.screen-term-item(v-for="item in t.items" :key="item") {{ item }}
</template>

<style>
.gradua-illustration-tutorial-screen {
  .tutorial-window { @apply overflow-hidden rounded-2xl border bg-card shadow-2xl shadow-primary/15; }
  .tutorial-window-bar {
    @apply flex items-center gap-1.5 border-b bg-muted px-4 py-2.5;
    > span { @apply size-2.5 rounded-full bg-border; }
  }
  .tutorial-window-url { @apply ml-3 rounded-md bg-card px-3 py-0.5 text-xs text-muted-foreground; }
  .tutorial-screen { @apply flex h-80 flex-col gap-3 p-5; }
  .tutorial-screen-enter-active, .tutorial-screen-leave-active { @apply transition duration-300; }
  .tutorial-screen-enter-from { @apply translate-y-3 opacity-0; }
  .tutorial-screen-leave-to { @apply -translate-y-3 opacity-0; }

  .screen-search { @apply flex items-center gap-2 rounded-xl border px-3 py-2.5 text-sm ring-4 ring-ring/10 [&_svg]:size-4 [&_svg]:text-muted-foreground; }
  .screen-caret { @apply -ml-1.5 h-4 w-px animate-pulse bg-foreground; }
  .screen-course {
    @apply flex items-center gap-3 rounded-xl border px-3 py-2.5;
    &.is-selected { @apply border-primary bg-secondary/60; }
  }
  .screen-mark { @apply grid h-8 w-12 shrink-0 place-items-center rounded-md bg-primary font-heading text-[0.65rem] font-bold text-primary-foreground; }
  .screen-strong { @apply text-sm font-semibold; }
  .screen-muted { @apply text-xs text-muted-foreground; }
  .screen-check { @apply ml-auto size-5 rounded-full bg-primary p-1 text-primary-foreground; }
  .screen-label { @apply text-xs font-semibold text-muted-foreground; }
  .screen-chips { @apply flex flex-wrap gap-2; }
  .screen-chip {
    @apply inline-flex items-center gap-1.5 rounded-lg border px-3 py-1.5 text-sm;
    &.is-done { @apply border-success/30 bg-success-soft font-medium text-success [&_svg]:size-3.5; }
  }
  .screen-note { @apply mt-auto flex items-center gap-2 rounded-xl bg-highlight-soft px-3 py-2.5 text-sm font-medium; }
  .screen-note-dot { @apply size-2 rounded-full bg-highlight; }
  .screen-forecast { @apply flex items-end justify-between gap-4 rounded-xl border p-4; }
  .screen-big { @apply font-heading text-3xl font-bold text-primary; }
  .screen-progress { @apply flex w-40 flex-col gap-1.5 text-right text-xs text-muted-foreground; }
  .screen-progress-bar {
    @apply h-2 overflow-hidden rounded-full bg-secondary;
    &::after { content: ''; @apply block h-full w-[62%] rounded-full bg-primary; }
  }
  .screen-terms { @apply grid flex-1 grid-cols-3 gap-2; }
  .screen-term { @apply flex flex-col gap-1.5 rounded-xl bg-muted p-2.5; }
  .screen-term-name { @apply text-xs font-semibold; }
  .screen-term-item { @apply rounded-md border-l-4 border-primary bg-card px-2 py-1 text-xs; }
}
</style>
