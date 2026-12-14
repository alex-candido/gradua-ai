<script setup lang="ts">
import { CalendarDays, Check, FlaskConical, Route, RefreshCw } from '@lucide/vue'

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
] as const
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
          IllustrationFeatureScreen(:kind="f.id")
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
}
</style>
