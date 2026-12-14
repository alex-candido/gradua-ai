<script setup lang="ts">
const open = defineModel<boolean>('open', { default: false })
const { track, hours, courses, tracks, weekly, maxFitting, courseOptions, changed, saving, failed, save, typical, limits } = usePreferencesSheet(open)
const NO_TRACK = 'none'
const NO_LIMIT = 'none'
const trackModel = computed({ get: () => track.value || NO_TRACK, set: (v: string) => { track.value = v === NO_TRACK ? '' : v } })
const coursesModel = computed({ get: () => courses.value || NO_LIMIT, set: (v: string) => { courses.value = v === NO_LIMIT ? '' : v } })
</script>

<template lang="pug">
PanelSheet(v-model:open="open" title="Preferências" description="Como você quer cursar daqui para frente. O plano é refeito ao salvar.")
  .gradua-preferences-sheet
    section.preferences-field
      h3.preferences-label Horas por semestre
      NumberStepper(
        v-model="hours" :min="limits.min" :max="limits.max" :step="limits.step" unit="horas por semestre"
        :hint="`~${weekly} h por semana`" label="Horas por semestre")

    section.preferences-field
      h3.preferences-label Cadeiras por semestre
      Select(v-model="coursesModel")
        SelectTrigger.w-full(aria-label="Cadeiras por semestre")
          SelectValue
        SelectContent
          SelectItem(:value="NO_LIMIT") Sem limite (só pelas horas)
          SelectItem(v-for="o in courseOptions" :key="o.value" :value="o.value" :disabled="!o.fits") {{ o.fits ? o.label : `${o.label} · passa do limite` }}
      p.preferences-hint Com {{ hours }} h, cabem até {{ maxFitting }} cadeiras de {{ typical }} h.

    section.preferences-field(v-if="tracks.length")
      h3.preferences-label Trilha
      Select(v-model="trackModel")
        SelectTrigger.w-full(aria-label="Trilha")
          SelectValue
        SelectContent
          SelectItem(:value="NO_TRACK") Ainda não sei
          SelectItem(v-for="t in tracks" :key="t.slug" :value="t.slug") {{ t.name }}
      p.preferences-hint O plano prioriza as optativas da trilha.

    p.preferences-error(v-if="failed" role="alert") Não deu para salvar. Tente de novo.

  template(#footer)
    Button.w-full(:disabled="!changed || saving" @click="save") {{ saving ? 'Salvando…' : 'Salvar e refazer o plano' }}
</template>

<style>
.gradua-preferences-sheet {
  @apply flex flex-col gap-6;
  .preferences-field { @apply flex flex-col gap-2; }
  .preferences-label { @apply text-sm font-semibold; }
  .preferences-hint { @apply text-sm text-muted-foreground; }
  .preferences-error { @apply text-sm text-destructive; }
}
</style>
