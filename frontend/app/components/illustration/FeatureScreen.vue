<script setup lang="ts">
import { ArrowRight, Check, FlaskConical } from '@lucide/vue'

defineProps<{ kind: 'plan' | 'cycle' | 'week' | 'whatif' }>()
const week = [
  { day: 'Seg', slots: [{ name: 'Cálculo II', row: 1, span: 2 }] },
  { day: 'Ter', slots: [{ name: 'Redes', row: 2, span: 2 }] },
  { day: 'Qua', slots: [{ name: 'Cálculo II', row: 1, span: 2 }, { name: 'Física II', row: 3, span: 1, clash: true }] },
  { day: 'Qui', slots: [{ name: 'Redes', row: 2, span: 2 }] },
  { day: 'Sex', slots: [{ name: 'Física II', row: 3, span: 1, clash: true }] },
]
</script>

<template lang="pug">
.gradua-illustration-feature-screen(aria-hidden="true")
  .feature-screen
    template(v-if="kind === 'plan'")
      .mock-forecast
        div
          p.mock-muted Formatura prevista
          p.mock-big 2028.2
        Badge(variant="secondary") 62% concluído
      .mock-terms
        .mock-term(v-for="t in [['2026.2', 'Cálculo II', 'Estruturas de Dados'], ['2027.1', 'Cálculo III', 'Redes'], ['2027.2', 'Compiladores', 'TCC I']]" :key="t[0]")
          p.mock-term-name {{ t[0] }}
          span.mock-term-item(v-for="item in t.slice(1)" :key="item") {{ item }}
    template(v-else-if="kind === 'cycle'")
      .mock-task
        span.mock-task-dot
        div
          p.mock-strong O semestre 2026.1 terminou
          p.mock-muted Marque o que você passou
      .mock-checks
        .mock-check.is-on(v-for="c in ['Cálculo I', 'Álgebra Linear', 'Programação']" :key="c")
          Check
          | {{ c }}
        .mock-check Física I
      Button.mock-cta(size="sm")
        | Atualizar meu plano
        ArrowRight(data-icon="inline-end")
    template(v-else-if="kind === 'week'")
      .mock-week
        .mock-day(v-for="d in week" :key="d.day")
          p.mock-day-name {{ d.day }}
          .mock-day-grid
            span.mock-slot(v-for="s in d.slots" :key="s.name" :class="{ 'is-clash': s.clash }" :style="{ gridRow: `${s.row} / span ${s.span}` }") {{ s.name }}
    template(v-else)
      .mock-whatif-bar
        FlaskConical
        | Modo E se? · trancar 2027.1
      .mock-compare
        div
          p.mock-muted Plano atual
          p.mock-big.is-muted 2028.2
        ArrowRight.mock-compare-arrow
        div
          p.mock-muted Com o cenário
          p.mock-big.is-highlight 2029.1
      .mock-actions
        Button(size="sm" variant="outline") Descartar
        Button(size="sm") Adotar cenário
</template>

<style>
.gradua-illustration-feature-screen {
  .feature-screen { @apply relative flex min-h-64 flex-col gap-3 rounded-2xl border bg-card p-5 shadow-xl shadow-primary/10; }
  .mock-muted { @apply text-xs text-muted-foreground; }
  .mock-strong { @apply text-sm font-semibold; }
  .mock-big { @apply font-heading text-3xl font-bold text-primary; &.is-muted { @apply text-muted-foreground line-through decoration-2; } &.is-highlight { @apply text-highlight; } }
  .mock-forecast { @apply flex items-end justify-between rounded-xl border p-4; }
  .mock-terms { @apply grid flex-1 grid-cols-3 gap-2; }
  .mock-term { @apply flex flex-col gap-1.5 rounded-xl bg-muted p-2.5; }
  .mock-term-name { @apply text-xs font-semibold; }
  .mock-term-item { @apply rounded-md border-l-4 border-primary bg-card px-2 py-1 text-xs; }
  .mock-task { @apply flex items-center gap-3 rounded-xl bg-highlight-soft p-3; }
  .mock-task-dot { @apply size-2.5 shrink-0 animate-pulse rounded-full bg-highlight; }
  .mock-checks { @apply grid grid-cols-2 gap-2; }
  .mock-check {
    @apply flex items-center gap-2 rounded-lg border px-3 py-2 text-sm text-muted-foreground;
    &.is-on { @apply border-success/30 bg-success-soft font-medium text-success [&_svg]:size-4; }
  }
  .mock-cta { @apply mt-auto self-end; }
  .mock-week { @apply grid flex-1 grid-cols-5 gap-1.5; }
  .mock-day-name { @apply pb-1 text-center text-xs font-semibold text-muted-foreground; }
  .mock-day-grid { @apply grid h-44 grid-rows-3 gap-1.5 rounded-lg bg-muted p-1; }
  .mock-slot {
    @apply rounded-md border-l-4 border-primary bg-card p-1.5 text-[0.65rem] leading-tight font-medium;
    &.is-clash { @apply border-blocked bg-blocked-soft; }
  }
  .mock-whatif-bar { @apply flex items-center gap-2 rounded-xl bg-highlight px-3 py-2 text-sm font-semibold text-white [&_svg]:size-4; }
  .mock-compare { @apply flex flex-1 items-center justify-around gap-4; }
  .mock-compare-arrow { @apply size-5 text-muted-foreground; }
  .mock-actions { @apply flex justify-end gap-2; }
}
</style>
