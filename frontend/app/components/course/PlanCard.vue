<script setup lang="ts">
import { ArrowRight, Check } from '@lucide/vue'
import type { RouteLocationRaw } from 'vue-router'
import type { CurriculumRef } from '~/types/gradua'

const props = defineProps<{ curricula: CurriculumRef[], code: string, to: RouteLocationRaw }>()
const emit = defineEmits<{ curriculum: [code: string] }>()
const model = computed({ get: () => props.code, set: (v: string) => emit('curriculum', v) })
const steps = ['Marque o que você já cursou', 'Diga quantas horas quer por semestre', 'Veja o plano e quando você se forma']
</script>

<template lang="pug">
aside.gradua-course-plan-card
  p.plan-card-title Planejar este curso
  p.plan-card-text De graça, em poucos minutos. A conta só é pedida para salvar o plano.
  .plan-card-field
    span.plan-card-label Estrutura curricular
    Select(v-if="curricula.length > 1" v-model="model")
      SelectTrigger.plan-card-select(aria-label="Estrutura curricular")
        SelectValue
      SelectContent
        SelectItem(v-for="c in curricula" :key="c.code" :value="c.code") {{ c.code }}{{ c.current ? ' · em vigor' : '' }}
    p.plan-card-static(v-else) {{ code }} · em vigor
  ol.plan-card-steps
    li(v-for="s in steps" :key="s")
      Check
      | {{ s }}
  Button.plan-card-button(size="lg" as-child)
    NuxtLink(:to="to")
      | Planejar este curso
      ArrowRight(data-icon="inline-end")
</template>

<style>
.gradua-course-plan-card {
  @apply flex flex-col gap-4 rounded-2xl border bg-card p-5 shadow-sm;
  .plan-card-title { @apply font-heading text-lg font-bold; }
  .plan-card-text { @apply -mt-2 text-sm text-pretty text-muted-foreground; }
  .plan-card-field { @apply flex flex-col gap-1.5; }
  .plan-card-label { @apply text-xs font-medium text-muted-foreground; }
  .plan-card-select { @apply h-10 w-full rounded-xl; }
  .plan-card-static { @apply rounded-xl border bg-muted/40 px-3 py-2 text-sm font-medium tabular-nums; }
  .plan-card-steps { @apply flex flex-col gap-2 border-t pt-4 text-sm; li { @apply flex items-start gap-2; } svg { @apply mt-0.5 size-4 shrink-0 text-success; } }
  .plan-card-button { @apply w-full; }
}
</style>
