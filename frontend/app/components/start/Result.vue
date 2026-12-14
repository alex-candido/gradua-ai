<script setup lang="ts">
import { CalendarCheck, ChevronRight, FlaskConical, Pencil, GraduationCap, SlidersHorizontal } from '@lucide/vue'
import type { PlanView } from '~/types/gradua'

import type { StartStep } from '~/composables/useStartWizard'

const props = defineProps<{ plan: PlanView, courseName: string, institution: string, choices: { step: StartStep, group: 'course' | 'preferences', label: string, value: string }[] }>()
const emit = defineEmits<{ edit: [step: StartStep] }>()
const { percentDone, graduation, remaining, terms } = usePlanResult(toRef(props, 'plan'))
const shown = useCountUp(percentDone)

const WEEKS_PER_TERM = 16
const next = computed(() => props.plan.terms[0])
const nextItems = computed(() => next.value?.components.slice(0, 3) ?? [])
const nextMore = computed(() => Math.max(0, (next.value?.components.length ?? 0) - nextItems.value.length))
const weekly = computed(() => Math.round((next.value?.hours ?? 0) / WEEKS_PER_TERM))
const nextFoot = computed(() => [
  nextMore.value ? `+${nextMore.value} ${nextMore.value === 1 ? 'cadeira' : 'cadeiras'}` : '',
  `~${weekly.value} h por semana`,
].filter(Boolean).join(' · '))
const choiceGroups = computed(() => [
  { title: 'Seu curso e histórico', items: props.choices.filter(c => c.group === 'course') },
  { title: 'Suas preferências', items: props.choices.filter(c => c.group === 'preferences') },
].filter(g => g.items.length))
const perks = [
  { icon: SlidersHorizontal, text: 'Ajustar cadeiras: fixar, adiar ou tirar do plano' },
  { icon: CalendarCheck, text: 'Registrar cada semestre; o plano se refaz sozinho' },
  { icon: FlaskConical, text: 'Simular "E se?" antes de decidir' },
]
</script>

<template lang="pug">
.gradua-start-result
  StartConfetti
  section.result-head
    ProgressRing(:value="shown" size="sm")
    div
      p.result-kicker {{ institution }} · {{ courseName }}
      h1.result-sentence
        | Você já fez #[strong {{ percentDone }}%] do curso. Faltam #[strong {{ remaining }} {{ remaining === 1 ? 'semestre' : 'semestres' }}]
        | e você se forma em #[strong.is-graduation {{ graduation }}].
  .result-groups
    .result-group(v-for="g in plan.progress.groups" :key="g.label")
      p.result-group-head
        span {{ g.label }}
        span {{ g.doneHours }}/{{ g.requiredHours }} h
      Progress(:model-value="percent(g.doneHours, g.requiredHours)")

  section.result-choices(aria-labelledby="result-choices-title")
    p#result-choices-title.result-label Como o plano foi montado
    .result-choices-group(v-for="g in choiceGroups" :key="g.title")
      p.result-choices-sub {{ g.title }}
      dl.result-choices-grid
        button.result-choice(v-for="c in g.items" :key="c.label" type="button" :title="`Mudar: ${c.label}`" @click="emit('edit', c.step)")
          dt {{ c.label }}
          dd {{ c.value }}
          Pencil

  section.result-next(v-if="next" aria-labelledby="result-next-title")
    p#result-next-title.result-label Seu próximo semestre · {{ next.label }}
    ul.result-next-list
      li(v-for="c in nextItems" :key="c.code")
        span.result-next-name {{ c.name }}
        span.result-next-hours {{ c.workloadHours }} h
    p.result-next-foot {{ nextFoot }}

  Sheet
    SheetTrigger(as-child)
      button.result-all(type="button")
        span Ver todos os semestres
        span.result-all-count {{ terms.length }}
        ChevronRight
    SheetContent.gradua-start-result-sheet(side="bottom")
      SheetHeader
        SheetTitle Seu plano, semestre a semestre
        SheetDescription Até a formatura em {{ graduation }}.
      .result-sheet-body
        TermTimeline(:terms="terms" label="Seu plano, semestre a semestre")
          template(#term="{ term, index }")
            TermColumn(:name="term.name" :hours="term.hours" :count="term.count")
              ComponentChip(v-for="c in term.components" :key="c.code" :name="c.name" :code="c.code" :hours="c.workloadHours" status="planned")
              p.result-graduation(v-if="index === terms.length - 1")
                GraduationCap
                | Formatura

  section.result-perks
    p.result-label Com o plano salvo, você pode
    ul
      li(v-for="p in perks" :key="p.text")
        span.result-perk-icon
          component(:is="p.icon")
        span {{ p.text }}
</template>

<style>
.gradua-start-result {
  @apply relative space-y-4;
  .result-head { @apply flex items-center gap-4; }
  .result-kicker { @apply text-xs font-semibold tracking-wide text-muted-foreground uppercase; }
  .result-sentence {
    @apply mt-1 font-heading text-xl leading-snug font-bold text-balance sm:text-2xl;
    strong { @apply text-primary; }
    .is-graduation { @apply text-highlight; }
  }
  .result-groups { @apply grid gap-3 sm:grid-cols-3; }
  .result-group-head { @apply mb-1 flex justify-between text-xs text-muted-foreground; span:first-child { @apply font-medium text-foreground; } }
  .result-label { @apply mb-2 text-xs font-semibold tracking-wide text-muted-foreground uppercase; }

  .result-choices { @apply space-y-3; }
  .result-choices-sub { @apply mb-1.5 text-xs font-medium text-foreground; }
  .result-choices-grid { @apply grid grid-cols-2 gap-2 sm:grid-cols-3; }
  .result-choice {
    @apply relative flex min-h-12 flex-col rounded-xl border bg-card px-3 py-2 pr-7 text-left transition hover:border-primary/40;
    &:focus-visible { @apply ring-3 ring-ring/30 outline-none; }
    dt { @apply text-xs text-muted-foreground; }
    dd { @apply line-clamp-2 text-sm leading-snug font-medium; }
    svg { @apply absolute top-2.5 right-2.5 size-3 text-muted-foreground opacity-60; }
  }
  .result-next { @apply rounded-2xl border-2 border-primary/20 bg-secondary/40 p-4; }
  .result-next-list {
    @apply divide-y rounded-xl bg-card;
    li { @apply flex items-center justify-between gap-3 px-3 py-2.5 text-sm; }
  }
  .result-next-name { @apply min-w-0 truncate font-medium; }
  .result-next-hours { @apply shrink-0 text-xs text-muted-foreground; }
  .result-next-foot { @apply mt-2 text-xs text-muted-foreground; }

  .result-all {
    @apply flex min-h-12 w-full items-center gap-2 rounded-2xl border bg-card px-4 text-left text-sm font-medium transition hover:bg-muted;
    &:focus-visible { @apply ring-3 ring-ring/30 outline-none; }
    span:first-child { @apply flex-1; }
    svg { @apply size-4 text-muted-foreground; }
  }
  .result-all-count { @apply rounded-full bg-muted px-2 py-0.5 text-xs text-muted-foreground; }

  .result-perks {
    @apply rounded-2xl border bg-card p-4;
    ul { @apply space-y-2.5; }
    li { @apply flex items-center gap-3 text-sm; }
  }
  .result-perk-icon { @apply grid size-8 shrink-0 place-items-center rounded-lg bg-secondary text-primary [&_svg]:size-4; }
}
.gradua-start-result-sheet {
  @apply max-h-[85dvh] rounded-t-3xl;
  .result-sheet-body { @apply min-w-0 overflow-y-auto px-4 pb-6; }
  .result-graduation { @apply flex items-center justify-center gap-1.5 rounded-lg bg-highlight-soft py-1.5 text-xs font-semibold text-highlight [&_svg]:size-4; }
}
</style>
