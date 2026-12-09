<script setup lang="ts">
defineProps<{ title?: string, subtitle?: string }>()
</script>

<template lang="pug">
section.gradua-site-section
  SiteContainer
    h2.section-title(v-if="title") {{ title }}
    p.section-subtitle(v-if="title && subtitle") {{ subtitle }}
    slot
</template>

<style>
.gradua-site-section {
  @apply py-12;
  .section-title { @apply font-display text-xl font-bold; }
  .section-subtitle { @apply mt-1 text-muted-foreground; }
  .section-title + :not(.section-subtitle), .section-subtitle + * { @apply mt-6; }
}
</style>
