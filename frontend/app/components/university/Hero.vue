<script setup lang="ts">
import { MapPin } from '@lucide/vue'
import type { InstitutionSummary } from '~/types/gradua'

defineProps<{ institution: InstitutionSummary, stats: { value: number, label: string }[] }>()
</script>

<template lang="pug">
section.gradua-university-hero
  SiteContainer
    SiteBreadcrumb(:items="[{ label: 'Início', to: '/' }, { label: institution.acronym }]")
    .university-hero-layout
      .university-hero-heading
        p.university-hero-eyebrow
          Badge(variant="outline") {{ institution.categoryLabel }}
          span.university-hero-place
            MapPin
            | {{ institution.city }}, {{ institution.state }}
        h1.university-hero-title #[span.university-hero-acronym {{ institution.acronym }}.] #[span.university-hero-name {{ institution.name }}.]
      .university-hero-side
        p.university-hero-lead Todos os cursos de graduação da {{ institution.acronym }} que o Gradua Aí já tem, com a estrutura curricular oficial de cada um. Ache o seu e veja o caminho até a formatura.
        dl.university-hero-stats
          .university-hero-stat(v-for="s in stats" :key="s.label")
            dt.university-hero-stat-label {{ s.label }}
            dd.university-hero-stat-value {{ s.value }}
</template>

<style>
.gradua-university-hero {
  @apply border-b bg-gradient-to-b from-primary/5 to-transparent pt-6 pb-12 md:pb-16;
  .university-hero-layout { @apply mt-8 grid gap-8 md:mt-12 lg:grid-cols-2 lg:gap-16; }
  .university-hero-eyebrow { @apply flex flex-wrap items-center gap-3 text-sm text-muted-foreground; }
  .university-hero-place { @apply inline-flex items-center gap-1 [&_svg]:size-3.5; }
  .university-hero-title { @apply mt-4 font-heading text-4xl leading-[1.08] font-bold tracking-tight text-balance sm:text-5xl; }
  .university-hero-acronym { @apply text-primary; }
  .university-hero-name { @apply text-muted-foreground/70; }
  .university-hero-side { @apply flex flex-col gap-8 lg:pt-10; }
  .university-hero-lead { @apply text-lg text-pretty text-muted-foreground; }
  .university-hero-stats { @apply grid grid-cols-3 gap-4; }
  .university-hero-stat { @apply flex flex-col-reverse justify-end gap-1 border-t pt-4; }
  .university-hero-stat-value { @apply font-heading text-3xl font-bold tracking-tight tabular-nums sm:text-4xl; }
  .university-hero-stat-label { @apply text-sm text-muted-foreground; }
}
</style>
