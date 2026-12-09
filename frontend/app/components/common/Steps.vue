<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'

defineProps<{ current: number, links?: (RouteLocationRaw | undefined)[] }>()
const steps = ['Curso', 'O que já cursei', 'Plano']
</script>

<template lang="pug">
ol.gradua-common-steps
  li.steps-item(
    v-for="(step, i) in steps" :key="step"
    :class="{ 'is-current': current === i + 1, 'is-done': current > i + 1 }")
    NuxtLink.steps-link(v-if="current !== i + 1 && links?.[i]" :to="links[i]")
      span.steps-number {{ i + 1 }}
      span {{ step }}
    span.steps-link(v-else :aria-current="current === i + 1 ? 'step' : undefined")
      span.steps-number {{ i + 1 }}
      span {{ step }}
</template>

<style>
.gradua-common-steps {
  @apply flex flex-wrap items-center gap-2 text-sm text-muted-foreground;
  .steps-item { @apply flex items-center gap-2; }
  .steps-item + .steps-item::before { content: ""; @apply h-px w-6 bg-line; }
  .steps-link { @apply flex items-center gap-2; }
  a.steps-link { @apply hover:text-brand; }
  a.steps-link:hover .steps-number { @apply border-brand; }
  .steps-number { @apply flex size-6 items-center justify-center rounded-full border border-line bg-white text-xs font-semibold; }
  .steps-item.is-current { @apply font-semibold text-ink; }
  .steps-item.is-current .steps-number { @apply border-brand bg-brand text-white; }
  .steps-item.is-done .steps-number { @apply border-brand text-brand; }
}
</style>
