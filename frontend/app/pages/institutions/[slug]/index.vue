<script setup lang="ts">
import { ArrowRight, RefreshCw, SearchX } from '@lucide/vue'

const {
  institution, status, notFound, failed, refresh, query, campus, degree, shift, options, campusCounts, groups, total,
  grouping, alphabetical, allCourses, campusCount, stats, filtering, activeFilters, clear, courseLink, updatedAt,
} = await useUniversityPage()

useSeoMeta({
  title: () => institution.value ? `${institution.value.acronym}: cursos de graduação · Gradua Aí` : 'Universidade não encontrada · Gradua Aí',
  description: () => institution.value ? `Os cursos da ${institution.value.name} com a estrutura curricular oficial de cada um.` : undefined,
})
</script>

<template lang="pug">
.gradua-page-university
  template(v-if="institution")
    UniversityHero(:institution="institution" :stats="stats")
    SiteContainer.university-body
      UniversityCourseFinder(
        v-model:query="query" v-model:campus="campus" v-model:degree="degree" v-model:shift="shift" v-model:grouping="grouping"
        :options="options" :campus-counts="campusCounts" :total="total" :all-count="allCourses.length" :campus-count="campusCount"
        :active-filters="activeFilters" :filtering="filtering" @clear="clear")
      .university-results(v-if="total")
        template(v-if="grouping === 'campus'")
          CourseGroup(v-for="g in groups" :key="g.name" :title="g.name" :count="g.courses.length")
            CourseCard(
              v-for="c in g.courses" :key="c.slug" :name="c.shortName" :degree="c.degree" :degree-label="c.degreeLabel"
              :shift-label="c.shiftLabel" :semesters="c.standardSemesters" :total-hours="c.totalHours" :to="courseLink(c.slug)")
        .university-az(v-else)
          CourseCard(
            v-for="c in alphabetical" :key="c.slug" :name="c.shortName" :degree="c.degree" :degree-label="c.degreeLabel"
            :shift-label="c.shiftLabel" :semesters="c.standardSemesters" :total-hours="c.totalHours" :campus="c.campus" :to="courseLink(c.slug)")
      .university-empty(v-else)
        span.university-empty-icon
          SearchX
        p.university-empty-title Nenhum curso com essa busca
        p.university-empty-text Tente outro nome ou tire os filtros. Se o seu curso não está na lista, peça a inclusão.
        .university-empty-actions
          Button(variant="ghost" @click="clear") Limpar busca e filtros
          Button(variant="link" as-child)
            NuxtLink(to="/institutional/contact")
              | Pedir inclusão
              ArrowRight(data-icon="inline-end")
      UniversityAbout(:acronym="institution.acronym" :updated-at="updatedAt")

  SiteContainer(v-else-if="notFound")
    .university-state
      p.university-state-code 404
      h1.university-state-title Não encontramos esta universidade
      p.university-state-text O endereço pode estar errado, ou ela ainda não está no Gradua Aí. Veja as universidades que já temos.
      Button(as-child)
        NuxtLink(:to="{ path: '/', hash: '#universidades' }") Ver as universidades

  SiteContainer(v-else-if="failed")
    .university-state
      h1.university-state-title Não foi possível carregar a universidade
      p.university-state-text Pode ser a conexão. Tente de novo em alguns segundos.
      Button(variant="outline" :disabled="status === 'pending'" @click="refresh()")
        RefreshCw(data-icon="inline-start")
        | Tentar de novo

  SiteContainer.university-loading(v-else)
    Skeleton.h-4.w-32
    Skeleton.mt-8.h-12(class="w-2/3")
    .university-loading-grid
      Skeleton.h-24.rounded-2xl(v-for="n in 6" :key="n")
</template>

<style>
.gradua-page-university {
  .university-body { @apply flex flex-col gap-6 py-10 md:py-14; }
  .university-results { @apply -mt-2; }
  .university-az { @apply mt-2 grid gap-3 sm:grid-cols-2 lg:grid-cols-3; }
  .university-empty { @apply flex flex-col items-center rounded-2xl border border-dashed px-6 py-12 text-center; }
  .university-empty-icon { @apply grid size-11 place-items-center rounded-xl bg-muted text-muted-foreground [&_svg]:size-5; }
  .university-empty-title { @apply mt-4 font-heading text-lg font-semibold; }
  .university-empty-text { @apply mt-1 max-w-md text-sm text-pretty text-muted-foreground; }
  .university-empty-actions { @apply mt-5 flex flex-wrap justify-center gap-2; }
  .university-state { @apply flex max-w-xl flex-col items-start gap-3 py-20 md:py-28; }
  .university-state-code { @apply font-heading text-sm font-semibold text-highlight; }
  .university-state-title { @apply font-heading text-3xl font-bold tracking-tight text-balance; }
  .university-state-text { @apply mb-2 text-muted-foreground text-pretty; }
  .university-loading { @apply py-10; }
  .university-loading-grid { @apply mt-12 grid gap-3 sm:grid-cols-2 lg:grid-cols-3; }
}
</style>
