<script setup lang="ts">
import { Search, TriangleAlert, Wand2 } from '@lucide/vue'
import type { CurriculumDetail, TranscriptCheck } from '~/types/gradua'
import type { StartDraft } from '~/composables/useStartWizard'

const props = defineProps<{ curriculum: CurriculumDetail | null, check: TranscriptCheck | null, loading: boolean, semester: number }>()
const draft = defineModel<StartDraft>({ required: true })
const {
  terms, electiveQuery, electives, shownElectives, activities, counts, doneSet, requires, toggle, markTerm, markUntil, setActivityHours, shortcut,
} = useCompletedPicker(draft, toRef(props, 'curriculum'), toRef(props, 'semester'))
</script>

<template lang="pug">
.gradua-start-completed
  .completed-main
    template(v-if="loading")
      Skeleton.h-12.rounded-2xl
      Skeleton.h-72.rounded-2xl
    p.completed-alerts(v-if="!loading && check?.alerts.length")
      TriangleAlert
      span {{ check.alerts.length }} {{ check.alerts.length === 1 ? 'cadeira marcada sem o pré-requisito' : 'cadeiras marcadas sem o pré-requisito' }}. Pode ser dispensa ou equivalência; não impede o plano.
    Tabs(v-if="!loading" default-value="mandatory")
      TabsList.completed-tabs
        TabsTrigger(value="mandatory") Obrigatórias #[Badge.completed-count(variant="secondary") {{ counts.mandatory }}]
        TabsTrigger(v-if="electives.length" value="electives") Optativas #[Badge.completed-count(variant="secondary") {{ counts.electives }}]
        TabsTrigger(v-if="activities.length" value="activities") Atividades #[Badge.completed-count(variant="secondary") {{ counts.activities }}]

      TabsContent.completed-panel(value="mandatory")
        .start-shortcut(v-if="shortcut > 1")
          Wand2
          p #[strong Atalho:] marque de uma vez as obrigatórias do 1º ao {{ shortcut - 1 }}º semestre.
          Button(size="sm" variant="secondary" @click="markUntil(shortcut)") Marcar
        TermTimeline(:terms="terms" label="Obrigatórias por semestre")
          template(#term="{ term }")
            TermColumn(:name="term.name" :hours="term.hours" :count="term.count" :progress="`${term.marked} de ${term.count} feitas`")
              template(#actions)
                button.completed-mark-all(type="button" @click="markTerm(term.number)") {{ term.marked === term.count ? 'Desmarcar' : 'Marcar todas' }}
              ComponentChip(
                v-for="i in term.items" :key="i.code" :name="i.name" :code="i.code" :hours="i.hours" :detail="requires(i)"
                :status="doneSet.has(i.code) ? 'done' : 'available'" @click="toggle(i.code)")

      TabsContent.completed-panel(value="electives")
        .start-search.is-small
          Search
          input(v-model="electiveQuery" type="search" placeholder="Buscar optativa" aria-label="Buscar optativa")
        .completed-grid
          ComponentChip(
            v-for="i in shownElectives" :key="i.code" :name="i.name" :code="i.code" :hours="i.hours" :detail="requires(i)"
            :status="doneSet.has(i.code) ? 'done' : 'available'" @click="toggle(i.code)")
        p.start-empty(v-if="!shownElectives.length") Nenhuma optativa com esse nome.

      TabsContent.completed-panel(value="activities")
        p.start-hint Informe quantas horas você já tem em cada atividade (estágio, extensão, complementares…).
        ul.completed-activities
          li(v-for="a in activities" :key="a.code")
            label(:for="`h-${a.code}`") {{ a.name }}
            .completed-hours
              Input(
                :id="`h-${a.code}`" type="number" min="0" max="9999" inputmode="numeric" placeholder="0"
                :model-value="draft.activityHours[a.code] || ''" @update:model-value="setActivityHours(a.code, String($event))")
              span de {{ a.hours }} h

</template>

<style>
.gradua-start-completed {
  @apply block;
  .completed-main { @apply min-w-0 space-y-4; > * { @apply min-w-0; } }
  .completed-panel { @apply min-w-0; }
  .completed-tabs { @apply mb-4 w-full sm:w-auto [&>button]:flex-1 [&>button]:px-2 sm:[&>button]:px-3; }
  .completed-count { @apply ml-1 hidden sm:inline-flex; }
  .completed-mark-all { @apply shrink-0 rounded-md px-1.5 py-0.5 text-xs font-semibold text-primary hover:bg-secondary; }
  .completed-panel { @apply space-y-4; }
  .completed-grid { @apply grid gap-2 sm:grid-cols-2 xl:grid-cols-3; }
  .completed-activities {
    @apply divide-y rounded-2xl border bg-card;
    li { @apply grid gap-2 px-4 py-3 sm:grid-cols-[1fr_auto] sm:items-center; }
    label { @apply text-sm font-medium; }
  }
  .completed-hours { @apply flex items-center gap-2 text-sm text-muted-foreground; input { @apply h-9 w-24 [appearance:textfield] [&::-webkit-inner-spin-button]:appearance-none; } }
  .completed-alerts { @apply flex items-start gap-2 rounded-xl bg-highlight-soft px-3 py-2 text-xs [&_svg]:mt-px [&_svg]:size-4 [&_svg]:shrink-0 [&_svg]:text-highlight; }
}
</style>
