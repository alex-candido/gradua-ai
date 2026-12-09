<script setup lang="ts">
import { ArrowUpRight } from '@lucide/vue'
import type { InstitutionSummary } from '~/types/gradua'

const props = defineProps<{ institutions: InstitutionSummary[] }>()
const { facts } = useTrustFacts(toRef(props, 'institutions'))
</script>

<template lang="pug">
section.gradua-landing-trust
  SiteContainer
    dl.trust-facts
      .trust-fact(v-for="f in facts" :key="f.label")
        dt.trust-label {{ f.label }}
        dd.trust-value {{ f.value }}
    p.trust-source
      | Estruturas curriculares tiradas dos documentos públicos de cada universidade.
      NuxtLink.trust-link(to="/transparency/data")
        | Ver de onde vêm os dados
        ArrowUpRight
</template>

<style>
.gradua-landing-trust {
  @apply border-y bg-card py-10;
  .trust-facts { @apply grid grid-cols-2 gap-y-6 md:grid-cols-4 md:divide-x; }
  .trust-fact { @apply flex flex-col-reverse items-center gap-1 px-4 text-center; }
  .trust-value { @apply font-heading text-3xl font-bold tracking-tight text-primary; }
  .trust-label { @apply text-sm text-muted-foreground; }
  .trust-source { @apply mt-8 flex flex-wrap items-center justify-center gap-x-2 gap-y-1 text-center text-sm text-muted-foreground; }
  .trust-link { @apply inline-flex items-center gap-1 font-medium text-primary hover:underline [&_svg]:size-4; }
}
</style>
