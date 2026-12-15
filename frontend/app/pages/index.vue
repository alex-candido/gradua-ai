<script setup lang="ts">
useSeoMeta({
  title: 'Gradua Aí · Planeje sua formatura',
  description: 'Encontre sua universidade, marque o que já cursou e receba um plano até a formatura.',
})
const { institutions, loading } = useLandingInstitutions()
</script>

<template lang="pug">
.gradua-page-home
  LandingHero(:institutions="institutions")
  LandingInstitutionGrid(:institutions="institutions" :loading="loading")
  LandingTutorial
  LandingFeatures
  LandingTrustBand(:institutions="institutions")
  LandingFinalCta
</template>
