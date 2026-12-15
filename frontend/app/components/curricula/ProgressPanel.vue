<script setup lang="ts">
import { ArrowRight } from '@lucide/vue'
import type { RouteLocationRaw } from 'vue-router'
import type { TranscriptCheck } from '~/types/gradua'

const props = defineProps<{ check: TranscriptCheck, planTo: RouteLocationRaw }>()
const total = computed(() => props.check.progress.total)
</script>

<template lang="pug">
aside.gradua-curricula-progress-panel#progress-panel
  .progress-panel-total
    span.progress-panel-percent {{ percent(total.doneHours, total.requiredHours) }}%
    span.progress-panel-hours {{ hoursOf(total.doneHours, total.requiredHours) }}
  .progress-panel-groups
    CommonProgressLine(
      v-for="g in check.progress.groups" :key="g.label" :label="g.label"
      :done="g.doneHours" :required="g.requiredHours")
  .progress-panel-alerts(v-if="check.alerts.length")
    p.progress-panel-alerts-title {{ count(check.alerts.length, 'aviso', 'avisos') }}
    ul.progress-panel-alerts-list
      li(v-for="alert in check.alerts" :key="alert.message")
        a.progress-panel-alert(:href="alert.target.startsWith('term-') ? `#${alert.target}` : `#c-${alert.target}`") {{ alert.message }}
    p.progress-panel-alerts-note Os avisos não impedem nada: pode haver equivalência ou dispensa.
  NuxtLink.btn-primary.progress-panel-action(:to="planTo")
    span Ver meu plano
    ArrowRight.size-4
</template>

<style>
.gradua-curricula-progress-panel {
  @apply card space-y-5;
  .progress-panel-total { @apply flex items-baseline justify-between; }
  .progress-panel-percent { @apply font-display text-4xl font-bold text-brand; }
  .progress-panel-hours { @apply text-sm text-muted-foreground; }
  .progress-panel-groups { @apply space-y-3; }
  .progress-panel-alerts { @apply rounded-lg bg-highlight-soft p-3 text-sm; }
  .progress-panel-alerts-title { @apply font-semibold text-ink; }
  .progress-panel-alerts-list { @apply mt-2 space-y-1.5; }
  .progress-panel-alert { @apply block hover:underline; }
  .progress-panel-alerts-note { @apply mt-2 text-xs text-muted-foreground; }
  .progress-panel-action { @apply w-full gap-2 py-3; }
}
</style>
