<script setup lang="ts">
import { ArrowRight, CalendarDays, Check, FlaskConical, Route, RefreshCw } from '@lucide/vue'

const features = [
  { id: 'plan', icon: Route, kicker: 'Plano até a formatura', title: 'Cada semestre já montado, do próximo ao último',
    text: 'O plano respeita pré-requisitos, carga horária e o que a sua universidade costuma ofertar. Fixe uma cadeira e o resto se reorganiza.',
    points: ['Formatura prevista sempre à vista', 'Optativas e atividades complementares contadas'] },
  { id: 'cycle', icon: RefreshCw, kicker: 'Ciclo do semestre', title: 'Lembra você no começo e no fim de cada semestre',
    text: 'No início, confirme o que vai cursar. No fim, marque o que passou. O plano se ajusta sozinho ao que aconteceu de verdade.',
    points: ['Uma tarefa por vez, sem planilha', 'Reprovou? O caminho é refeito na hora'] },
  { id: 'week', icon: CalendarDays, kicker: 'Minha semana', title: 'As cadeiras do semestre na grade de horários',
    text: 'Cole o código de horário do SIGAA (como 24M12) e veja a sua semana. Choques de horário aparecem antes da matrícula.',
    points: ['Exporta para o calendário do celular', 'Choques destacados em vermelho'] },
  { id: 'whatif', icon: FlaskConical, kicker: 'E se?', title: 'Teste cenários sem mexer no seu plano',
    text: 'E se eu trancar um semestre? E se fizer mais uma cadeira nas férias? Veja a nova data de formatura antes de decidir.',
    points: ['Compara com o plano atual', 'Descarte ou adote o cenário com um toque'] },
]
const week = [
  { day: 'Seg', slots: [{ name: 'Cálculo II', row: 1, span: 2 }] },
  { day: 'Ter', slots: [{ name: 'Redes', row: 2, span: 2 }] },
  { day: 'Qua', slots: [{ name: 'Cálculo II', row: 1, span: 2 }, { name: 'Física II', row: 3, span: 1, clash: true }] },
  { day: 'Qui', slots: [{ name: 'Redes', row: 2, span: 2 }] },
  { day: 'Sex', slots: [{ name: 'Física II', row: 3, span: 1, clash: true }] },
]
</script>

<template lang="pug">
section.gradua-landing-features
  SiteContainer
    .features-head
      p.features-kicker O que você ganha
      h2.features-title Um app para o curso inteiro, não só para a matrícula
    .features-list
      article.feature-row(v-for="(f, index) in features" :key="f.id" :class="{ 'is-reversed': index % 2 === 1 }")
        .feature-copy
          span.feature-icon
            component(:is="f.icon")
          p.feature-kicker {{ f.kicker }}
          h3.feature-title {{ f.title }}
          p.feature-text {{ f.text }}
          ul.feature-points
            li(v-for="p in f.points" :key="p")
              Check
              | {{ p }}
        .feature-visual(aria-hidden="true")
          .feature-screen
            template(v-if="f.id === 'plan'")
              .mock-forecast
                div
                  p.mock-muted Formatura prevista
                  p.mock-big 2028.2
                Badge(variant="secondary") 62% concluído
              .mock-terms
                .mock-term(v-for="t in [['2026.2', 'Cálculo II', 'Estruturas de Dados'], ['2027.1', 'Cálculo III', 'Redes'], ['2027.2', 'Compiladores', 'TCC I']]" :key="t[0]")
                  p.mock-term-name {{ t[0] }}
                  span.mock-term-item(v-for="item in t.slice(1)" :key="item") {{ item }}
            template(v-else-if="f.id === 'cycle'")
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
                ArrowRight
            template(v-else-if="f.id === 'week'")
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
.gradua-landing-features {
  @apply py-20 md:py-28;
  .features-head { @apply mx-auto max-w-2xl text-center; }
  .features-kicker { @apply text-sm font-semibold tracking-wide text-highlight uppercase; }
  .features-title { @apply mt-2 font-heading text-3xl font-bold tracking-tight text-balance sm:text-4xl; }
  .features-list { @apply mt-16 space-y-20 md:space-y-28; }

  .feature-row {
    @apply grid items-center gap-10 md:grid-cols-2 md:gap-16;
    &.is-reversed .feature-visual { @apply md:order-first; }
  }
  .feature-icon { @apply grid size-11 place-items-center rounded-xl bg-secondary text-primary [&_svg]:size-5; }
  .feature-kicker { @apply mt-5 text-sm font-semibold text-primary; }
  .feature-title { @apply mt-2 font-heading text-2xl font-bold tracking-tight text-balance sm:text-3xl; }
  .feature-text { @apply mt-4 text-pretty text-muted-foreground; }
  .feature-points {
    @apply mt-6 space-y-2.5 text-sm font-medium;
    li { @apply flex items-center gap-2.5; }
    svg { @apply size-5 shrink-0 rounded-full bg-success-soft p-1 text-success; }
  }

  .feature-visual { @apply relative rounded-3xl bg-secondary p-6 sm:p-10; }
  .feature-visual::before {
    content: '';
    @apply absolute inset-0 rounded-3xl opacity-70;
    background-image: radial-gradient(var(--border) 1px, transparent 1px);
    background-size: 16px 16px;
  }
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
