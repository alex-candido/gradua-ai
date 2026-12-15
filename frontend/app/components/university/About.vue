<script setup lang="ts">
import { ArrowRight, FileCheck } from '@lucide/vue'

defineProps<{ acronym: string, updatedAt: string | null }>()
</script>

<template lang="pug">
section.gradua-university-about
  span.university-about-icon
    FileCheck
  .university-about-body
    h2.university-about-title De onde vêm estes dados
    p.university-about-text As estruturas curriculares da {{ acronym }} vêm de documentos públicos: o SIGAA e o projeto pedagógico de cada curso.
    p.university-about-date(v-if="updatedAt") Atualizado em {{ updatedAt }}
  Button(variant="link" as-child)
    NuxtLink(to="/transparency/data")
      | Ver as fontes
      ArrowRight(data-icon="inline-end")
</template>

<style>
.gradua-university-about {
  @apply flex flex-col gap-4 rounded-2xl border bg-card p-5 sm:flex-row sm:items-center sm:gap-5 sm:p-6;
  .university-about-icon { @apply grid size-10 shrink-0 place-items-center rounded-xl bg-primary/8 text-primary [&_svg]:size-5; }
  .university-about-body { @apply flex-1; }
  .university-about-title { @apply font-heading font-semibold; }
  .university-about-text { @apply mt-1 text-sm text-pretty text-muted-foreground; }
  .university-about-date { @apply mt-1 text-xs text-muted-foreground tabular-nums; }
}
</style>
