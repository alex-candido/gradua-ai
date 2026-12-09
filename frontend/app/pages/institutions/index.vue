<script setup lang="ts">
useSeoMeta({ title: 'Instituições · Gradua Aí' })
const { filters, filtered, states, found, update, clear } = useInstitutionSearch()
</script>

<template lang="pug">
.gradua-page-institutions
  SiteSection(title="Instituições" subtitle="Comece pela instituição onde você estuda.")
    HomeInstitutionSearch(:filters="filters" :states="states" @update="update")
    HomeInstitutionResults(
      :items="found" :q="filters.q" :category="filters.category" :filtered="filtered"
      @clear="clear" @show-category="update({ category: $event })")
</template>
