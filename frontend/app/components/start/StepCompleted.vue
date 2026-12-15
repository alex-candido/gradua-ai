<script setup lang="ts">
import { Check, ChevronDown, Search, TriangleAlert, Wand2 } from '@lucide/vue'
import type { CurriculumDetail, TranscriptCheck } from '~/types/gradua'
import type { StartDraft } from '~/composables/useStartWizard'

const props = defineProps<{ curriculum: CurriculumDetail | null, check: TranscriptCheck | null, loading: boolean, semester: number }>()
const draft = defineModel<StartDraft>({ required: true })
const {
  terms, electiveQuery, electives, shownElectives, activities, counts, doneSet, requires, toggle, markTerm, markUntil, setActivityHours, shortcut,
} = useCompletedPicker(draft, toRef(props, 'curriculum'), toRef(props, 'semester'))
const open = ref<number | null>(null)
// Abre o primeiro semestre que ainda tem cadeira por marcar.
watch(terms, (list) => {
  if (open.value === null && list.length) open.value = (list.find(t => t.marked < t.count) ?? list[0]!).number
}, { immediate: true })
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
        .completed-terms
          section.completed-term(v-for="term in terms" :key="term.key" :class="{ 'is-open': open === term.number }")
            .completed-term-head
              button.completed-term-toggle(
                type="button" :aria-expanded="open === term.number" :aria-controls="`term-${term.number}`"
                @click="open = open === term.number ? null : term.number")
                span.completed-term-name {{ term.name }}
                span.completed-term-count(:class="{ 'is-full': term.marked === term.count }") {{ term.marked }} de {{ term.count }}
                ChevronDown.completed-term-caret
              button.completed-mark-all(type="button" @click="markTerm(term.number)") {{ term.marked === term.count ? 'Desmarcar' : 'Marcar todas' }}
            ul.completed-items(v-if="open === term.number" :id="`term-${term.number}`")
              li(v-for="i in term.items" :key="i.code")
                button.completed-item(type="button" role="checkbox" :aria-checked="doneSet.has(i.code)" :class="{ 'is-done': doneSet.has(i.code) }" @click="toggle(i.code)")
                  span.completed-box
                    Check
                  span.completed-item-body
                    span.completed-item-name {{ i.name }}
                    span.completed-item-meta {{ i.code }} · {{ i.hours }} h
                    span.completed-item-req(v-if="requires(i)") {{ requires(i) }}

      TabsContent.completed-panel(value="electives")
        .start-search.is-small
          Search
          input(v-model="electiveQuery" type="search" placeholder="Buscar optativa" aria-label="Buscar optativa")
        ul.completed-items.is-list(v-if="shownElectives.length")
          li(v-for="i in shownElectives" :key="i.code")
            button.completed-item(type="button" role="checkbox" :aria-checked="doneSet.has(i.code)" :class="{ 'is-done': doneSet.has(i.code) }" @click="toggle(i.code)")
              span.completed-box
                Check
              span.completed-item-body
                span.completed-item-name {{ i.name }}
                span.completed-item-meta {{ i.code }} · {{ i.hours }} h
                span.completed-item-req(v-if="requires(i)") {{ requires(i) }}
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
  .completed-mark-all { @apply shrink-0 rounded-md px-2 py-1 text-xs font-semibold text-primary hover:bg-secondary; }
  .completed-terms { @apply divide-y overflow-hidden rounded-2xl border bg-card; }
  .completed-term-head { @apply flex items-center gap-2 pr-3; }
  .completed-term-toggle { @apply flex min-h-12 flex-1 items-center gap-3 px-4 py-3 text-left; }
  .completed-term-name { @apply flex-1 font-medium; }
  .completed-term-count { @apply rounded-full bg-muted px-2 py-0.5 text-xs font-medium text-muted-foreground; &.is-full { @apply bg-success-soft text-success; } }
  .completed-term-caret { @apply size-4 text-muted-foreground transition-transform; .is-open & { @apply rotate-180; } }
  .completed-items { @apply space-y-0.5 px-2 pb-2; &.is-list { @apply grid gap-0.5 space-y-0 rounded-2xl border bg-card p-2 sm:grid-cols-2; } }
  .completed-item {
    @apply flex min-h-12 w-full items-start gap-3 rounded-xl px-2 py-2.5 text-left transition hover:bg-muted;
    &:focus-visible { @apply ring-3 ring-ring/30 outline-none; }
  }
  .completed-box {
    @apply mt-0.5 grid size-5 shrink-0 place-items-center rounded-md border-2 text-transparent transition [&_svg]:size-3;
    .is-done & { @apply border-primary bg-primary text-primary-foreground; }
  }
  .completed-item-body { @apply flex min-w-0 flex-col; }
  .completed-item-name { @apply text-sm font-medium leading-snug; }
  .completed-item-meta { @apply text-xs text-muted-foreground; }
  .completed-item-req { @apply mt-0.5 text-xs text-muted-foreground; }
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
