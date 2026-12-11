<script setup lang="ts">
const route = useRoute()
const slug = route.params.course as string
const code = computed(() => (route.query.curriculum as string | undefined) || undefined)
const { fetchCurriculum } = useCurricula()
const { data: detail, error } = await useAsyncData(() => `curriculum:${slug}:${code.value ?? ''}`, () => fetchCurriculum(slug, code.value))
if (error.value || !detail.value) {
  throw createError({ statusCode: 404, statusMessage: 'Estrutura curricular não encontrada', fatal: true })
}
const curriculum = computed(() => detail.value!)
const course = computed(() => curriculum.value.course)
useSeoMeta({ title: () => `Mapa de pré-requisitos · ${course.value.name} · Gradua Aí` })

const { done } = useStudentState()
const crumbs = computed(() => courseCrumbs(curriculum.value))
const editTo = computed(() => ({ path: `/old/courses/${slug}`, query: route.query }))
</script>

<template lang="pug">
.gradua-page-prerequisite-map
  .prerequisite-map-top
    SiteContainer
      .prerequisite-map-top-inner
        SiteBreadcrumb(:items="[...crumbs, { label: course.name, to: editTo }, { label: 'Mapa de pré-requisitos' }]")
        h1.prerequisite-map-title Mapa de pré-requisitos
        p.prerequisite-map-lead {{ course.name }} · estrutura {{ curriculum.code }}
  SiteContainer
    .prerequisite-map-body
      CurriculaPrerequisiteMap(:items="curriculum.components" :done="done")
</template>

<style>
.gradua-page-prerequisite-map {
  .prerequisite-map-top { @apply border-b border-line bg-white; }
  .prerequisite-map-top-inner { @apply space-y-2 py-6; }
  .prerequisite-map-title { @apply text-2xl font-bold; }
  .prerequisite-map-lead { @apply text-sm text-muted-foreground; }
  .prerequisite-map-body { @apply py-8; }
}
</style>
