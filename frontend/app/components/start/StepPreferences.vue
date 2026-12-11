<script setup lang="ts">
import type { CurriculumDetail } from '~/types/gradua'
import type { StartDraft } from '~/composables/useStartWizard'

const props = defineProps<{ curriculum: CurriculumDetail | null }>()
const draft = defineModel<StartDraft>({ required: true })
const { tracks, hourOptions, courseOptions, maxFitting, typical } = usePlanPreferences(draft, toRef(props, 'curriculum'))
</script>

<template lang="pug">
.gradua-start-step
  section.preferences-block(v-if="tracks.length")
    h2.preferences-title Trilha ou ênfase
    p.start-hint O plano prioriza as optativas da trilha escolhida. Dá para trocar depois.
    .start-grid(role="radiogroup" aria-label="Trilha")
      StartChoiceCard(title="Ainda não sei" meta="Optativas sem preferência" :selected="!draft.track" @click="draft.track = ''")
      StartChoiceCard(
        v-for="t in tracks" :key="t.slug" :title="t.name" :meta="t.description ?? `${t.components.length} cadeiras`"
        :selected="draft.track === t.slug" @click="draft.track = t.slug")

  section.preferences-block
    h2.preferences-title Horas por semestre
    p.start-hint O máximo de carga em cada semestre, e quanto isso dá por semana de aula.
    .preferences-options(role="radiogroup" aria-label="Horas por semestre")
      button.preferences-option(
        v-for="h in hourOptions" :key="h.value" type="button" role="radio" :aria-checked="draft.maxHours === h.value"
        :class="{ 'is-on': draft.maxHours === h.value }" @click="draft.maxHours = h.value")
        strong até {{ h.hours }} h
        span ~{{ h.weekly }} h/semana

  section.preferences-block
    h2.preferences-title Cadeiras por semestre
    p.start-hint
      | Com até {{ draft.maxHours }} h, cabem no máximo #[strong {{ maxFitting }} cadeiras] de {{ typical }} h.
      |  Opções acima disso não fecham com as horas.
    .preferences-options(role="radiogroup" aria-label="Cadeiras por semestre")
      button.preferences-option(
        type="button" role="radio" :aria-checked="!draft.maxCourses" :class="{ 'is-on': !draft.maxCourses }" @click="draft.maxCourses = ''")
        strong Sem limite
        span só pelas horas
      button.preferences-option(
        v-for="n in courseOptions" :key="n.value" type="button" role="radio" :aria-checked="draft.maxCourses === n.value"
        :disabled="!n.fits" :class="{ 'is-on': draft.maxCourses === n.value }" @click="draft.maxCourses = n.value")
        strong até {{ n.count }}
        span {{ n.fits ? `~${n.weekly} h/semana` : 'passa do limite' }}
</template>

<style>
.gradua-start-step {
  .preferences-block { @apply space-y-3 pb-4; }
  .preferences-title { @apply font-heading text-lg font-bold; }
  .preferences-options { @apply flex flex-wrap gap-2; }
  .preferences-option {
    @apply flex min-w-24 flex-1 basis-[30%] flex-col items-center gap-0.5 rounded-2xl sm:basis-0 border-2 bg-card px-3 py-3 text-center transition hover:border-primary/40;
    strong { @apply text-sm; }
    span { @apply text-xs text-muted-foreground; }
    &.is-on { @apply border-primary bg-secondary/50; }
    &:disabled { @apply cursor-not-allowed border-dashed opacity-50 hover:border-border; }
  }
}
</style>
