<script setup lang="ts">
import { ArrowLeft, Construction } from '@lucide/vue'

const props = defineProps<{ title: string, route: string, summary: string, sections: string[], access?: 'public' | 'account' }>()
useSeoMeta({ title: `${props.title} · Gradua Aí`, robots: 'noindex' })
</script>

<template lang="pug">
SiteContainer.gradua-planned-page
  Badge.planned-badge(variant="outline")
    Construction
    | Em construção
  h1.planned-title {{ title }}
  p.planned-route
    code {{ route }}
    span · {{ access === 'account' ? 'precisa de conta' : 'pública' }}
  p.planned-summary {{ summary }}
  .planned-box
    p.planned-box-title O que vai ter aqui
    ol.planned-list
      li(v-for="s in sections" :key="s") {{ s }}
  Button(variant="link" as-child)
    NuxtLink(to="/")
      ArrowLeft(data-icon="inline-start")
      | Voltar ao início
</template>

<style>
.gradua-planned-page {
  @apply max-w-2xl py-16 md:py-24;
  .planned-badge { @apply gap-1.5 rounded-full [&_svg]:size-3.5 [&_svg]:text-highlight; }
  .planned-title { @apply mt-4 font-heading text-3xl font-bold tracking-tight sm:text-4xl; }
  .planned-route { @apply mt-2 flex items-center gap-2 text-sm text-muted-foreground; code { @apply rounded bg-muted px-1.5 py-0.5 text-foreground; } }
  .planned-summary { @apply mt-5 text-lg text-pretty text-muted-foreground; }
  .planned-box { @apply my-8 rounded-2xl border bg-card p-6; }
  .planned-box-title { @apply font-heading font-semibold; }
  .planned-list { @apply mt-3 list-decimal space-y-2 pl-5 text-sm; }
}
</style>
