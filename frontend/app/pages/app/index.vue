<script setup lang="ts">
import { Sparkles } from '@lucide/vue'

definePageMeta({ layout: false, middleware: 'account' })
useSeoMeta({ title: 'Meu curso · Gradua Aí', robots: 'noindex' })

const { offer, failed, importing, importFailed, importPlan, startFresh, retry } = useAppEntry()
</script>

<template lang="pug">
.gradua-page-app-entry
  AppTopBar
  main.app-entry-main
    section.app-entry-card(v-if="offer")
      span.app-entry-icon
        Sparkles
      h1.app-entry-title Encontramos um plano neste navegador
      p.app-entry-text Ele foi montado antes de você ter conta. Trazer para a sua conta? Assim ele fica salvo em qualquer aparelho.
      p.app-entry-error(v-if="importFailed" role="alert") Não deu para trazer o plano. Tente de novo ou monte um novo.
      .app-entry-actions
        Button(variant="outline" :disabled="importing" @click="startFresh") Montar um novo
        Button(:disabled="importing" @click="importPlan") {{ importing ? 'Trazendo…' : 'Trazer para a conta' }}
    Alert(v-else-if="failed" variant="destructive")
      AlertTitle Não deu para abrir o seu curso
      AlertDescription
        | Tente de novo em instantes.
        Button.mt-3(size="sm" variant="outline" @click="retry") Tentar de novo
    .app-entry-loading(v-else)
      Skeleton.h-28.rounded-2xl(v-for="n in 4" :key="n")
  AppTabBar
  AuthModal
</template>

<style>
.gradua-page-app-entry {
  @apply min-h-dvh bg-background pb-20 sm:pb-10;
  .app-entry-main { @apply mx-auto max-w-6xl px-4 py-6 sm:px-6; }
  .app-entry-card { @apply mt-10 flex flex-col items-center gap-3 rounded-3xl border border-dashed bg-card p-10 text-center; }
  .app-entry-icon { @apply grid size-12 place-items-center rounded-2xl bg-secondary text-primary [&_svg]:size-6; }
  .app-entry-title { @apply font-heading text-xl font-bold; }
  .app-entry-text { @apply mb-2 max-w-sm text-sm text-muted-foreground; }
  .app-entry-error { @apply text-sm text-destructive; }
  .app-entry-actions { @apply flex flex-wrap justify-center gap-2; }
  .app-entry-loading { @apply grid gap-3 sm:grid-cols-4; }
}
</style>
