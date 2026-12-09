<script setup lang="ts">
import { ArrowUpRight, MapPin, Plus } from '@lucide/vue'
import type { InstitutionSummary } from '~/types/gradua'

const props = defineProps<{ institutions: InstitutionSummary[], loading: boolean }>()
const { state, states, shown, totalCourses } = useInstitutionGrid(toRef(props, 'institutions'))
</script>

<template lang="pug">
section#universidades.gradua-landing-institutions
  SiteContainer
    .institutions-head
      div
        p.institutions-kicker Universidades
        h2.institutions-title Encontre a sua e comece pelo curso
        p.institutions-lead
          | {{ institutions.length }} universidades e {{ totalCourses.toLocaleString('pt-BR') }} cursos,
          | com as estruturas curriculares oficiais.
      Button(variant="outline" as-child)
        NuxtLink(to="/institutions")
          | Ver todas
          ArrowUpRight

    Tabs.institutions-tabs(v-model="state")
      TabsList.institutions-tablist
        TabsTrigger(value="all") Todas
        TabsTrigger(v-for="uf in states" :key="uf" :value="uf") {{ uf }}

    TransitionGroup.institutions-grid(tag="div" name="institutions-card")
      template(v-if="loading")
        Skeleton.institutions-skeleton(v-for="n in 8" :key="`s${n}`")
      template(v-else)
        NuxtLink.institution-card.group(v-for="i in shown" :key="i.slug" :to="`/institutions/${i.slug}`")
          .institution-card-top
            span.institution-mark {{ i.acronym }}
            ArrowUpRight.institution-arrow
          p.institution-name {{ i.name }}
          .institution-meta
            span.institution-place
              MapPin
              | {{ i.city }}, {{ i.state }}
            span {{ i.courseCount }} cursos
          Badge.institution-badge(variant="secondary") {{ i.categoryLabel }}
        NuxtLink.institution-card.is-request(key="request" to="/institutional/contact")
          span.institution-request-icon
            Plus
          p.institution-name Sua universidade não está aqui?
          p.institution-request-text Peça a inclusão e avisamos quando chegar.
</template>

<style>
.gradua-landing-institutions {
  @apply border-y bg-card py-20;
  .institutions-head { @apply flex flex-wrap items-end justify-between gap-6; }
  .institutions-kicker { @apply text-sm font-semibold tracking-wide text-highlight uppercase; }
  .institutions-title { @apply mt-2 font-heading text-3xl font-bold tracking-tight text-balance sm:text-4xl; }
  .institutions-lead { @apply mt-3 max-w-xl text-muted-foreground; }
  .institutions-tabs { @apply mt-10; }
  .institutions-tablist { @apply h-auto max-w-full flex-wrap justify-start; }
  .institutions-grid { @apply mt-6 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4; }
  .institutions-skeleton { @apply h-44 rounded-2xl; }

  .institution-card {
    @apply relative flex min-h-44 flex-col rounded-2xl border bg-background p-5 transition duration-200;
    &:hover { @apply -translate-y-0.5 border-primary/40 bg-card shadow-lg shadow-primary/10; }
    &:focus-visible { @apply ring-4 ring-ring/20 outline-none; }
    &.is-request { @apply items-start justify-center border-dashed bg-transparent; }
  }
  .institution-card-top { @apply flex items-start justify-between; }
  .institution-mark { @apply rounded-lg bg-primary px-2.5 py-1 font-heading text-sm font-bold tracking-wide text-primary-foreground; }
  .institution-arrow { @apply size-4 text-muted-foreground transition group-hover:translate-x-0.5 group-hover:-translate-y-0.5 group-hover:text-primary; }
  .institution-name { @apply mt-4 line-clamp-2 font-medium leading-snug; }
  .institution-meta { @apply mt-auto flex flex-wrap items-center gap-x-3 gap-y-1 pt-4 text-xs text-muted-foreground; }
  .institution-place { @apply inline-flex items-center gap-1 [&_svg]:size-3.5; }
  .institution-badge { @apply absolute top-5 right-11; }
  .institution-request-icon { @apply grid size-9 place-items-center rounded-xl bg-highlight-soft text-highlight [&_svg]:size-4; }
  .institution-request-text { @apply mt-1 text-sm text-muted-foreground; }

  .institutions-card-enter-active { @apply transition duration-300; }
  .institutions-card-enter-from { @apply translate-y-2 opacity-0; }
  .institutions-card-leave-active { @apply hidden; }
}
</style>
