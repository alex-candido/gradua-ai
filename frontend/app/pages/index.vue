<script setup lang="ts">
useSeoMeta({
  title: 'Gradua Aí · Planeje sua formatura',
  description: 'Encontre sua instituição, marque o que já cursou e receba um plano até a formatura.',
})
</script>

<template lang="pug">
.gradua-page-home
  HomeHero
  #cursos
    SiteSection(title="Encontre seu curso" subtitle="Busque pelo nome do curso, da instituição ou do campus.")
      HomeCourseFinder
  #como-funciona.gradua-page-home-how
    SiteSection(title="Como funciona")
      HomeHowItWorks
</template>

<style>
.gradua-page-home-how { @apply border-t border-line bg-white; }
</style>
