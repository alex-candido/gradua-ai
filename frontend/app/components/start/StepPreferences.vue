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
      StartChoiceCard(
        v-for="h in hourOptions" :key="h.value" compact :title="`até ${h.hours} h`" :meta="`~${h.weekly} h/semana`"
        :selected="draft.maxHours === h.value" @click="draft.maxHours = h.value")

  section.preferences-block
    h2.preferences-title Cadeiras por semestre
    p.start-hint
      | Com até {{ draft.maxHours }} h, cabem no máximo #[strong {{ maxFitting }} cadeiras] de {{ typical }} h.
      |  Opções acima disso não fecham com as horas.
    .preferences-options.is-courses(role="radiogroup" aria-label="Cadeiras por semestre")
      StartChoiceCard(compact title="Sem limite" meta="só pelas horas" :selected="!draft.maxCourses" @click="draft.maxCourses = ''")
      StartChoiceCard(
        v-for="n in courseOptions" :key="n.value" compact :title="`até ${n.count}`" :disabled="!n.fits"
        :meta="n.fits ? `~${n.weekly} h/semana` : 'passa do limite'" :selected="draft.maxCourses === n.value" @click="draft.maxCourses = n.value")
</template>

<style>
.gradua-start-step {
  .preferences-block { @apply space-y-3 pb-4; }
  .preferences-title { @apply font-heading text-lg font-bold; }
  .preferences-options { @apply grid grid-cols-3 gap-2 sm:grid-cols-5; }
  .preferences-options.is-courses { @apply sm:grid-cols-7; }
}
</style>
