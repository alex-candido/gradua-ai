<script setup lang="ts">
const route = useRoute()
const slug = route.params.slug as string
const { fetchInstitution } = useInstitutions()
const { data: detail, error } = await useAsyncData(`institution:${slug}`, () => fetchInstitution(slug))
if (error.value || !detail.value) {
  throw createError({ statusCode: 404, statusMessage: 'Instituição não encontrada', fatal: true })
}
const institution = computed(() => detail.value!.institution)
useSeoMeta({
  title: () => `${institution.value.acronym} · Gradua Aí`,
  description: () => institution.value.name,
})

const { filters, filtered, options, allCourses, groups, update, clear } = useCourseSearch(detail)
const summary = computed(() => [
  count(allCourses.value.length, 'curso', 'cursos'),
  count(detail.value!.campuses.length, 'campus', 'campi'),
].join(' · '))
</script>

<template lang="pug">
.gradua-page-institution
  .institution-top
    SiteContainer
      .institution-top-inner
        SiteBreadcrumb(:items="[{ label: 'Início', to: '/old/institutions' }, { label: institution.acronym }]")
        InstitutionsHeader(:institution="institution" :summary="summary")
  SiteContainer
    .institution-body
      InstitutionsCourseSearch(
        v-if="allCourses.length" :filters="filters" @update="update"
        :campuses="options.campuses" :shifts="options.shifts" :degrees="options.degrees")
      InstitutionsCourseResults(
        :campuses="groups" :acronym="institution.acronym" :campus="filters.campus"
        :filtered="filtered" :has-courses="allCourses.length > 0"
        @clear="clear" @show-campus="update({ campus: $event })")
</template>

<style>
.gradua-page-institution {
  .institution-top { @apply border-b border-line bg-white; }
  .institution-top-inner { @apply py-6; }
  .institution-body { @apply py-8; }
}
</style>
