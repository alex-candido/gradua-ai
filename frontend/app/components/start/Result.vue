<script setup lang="ts">
import { GraduationCap } from '@lucide/vue'
import type { PlanView } from '~/types/gradua'

const props = defineProps<{ plan: PlanView, courseName: string, institution: string }>()
const { percentDone, graduation, remaining, terms } = usePlanResult(toRef(props, 'plan'))
const shown = useCountUp(percentDone)
</script>

<template lang="pug">
.gradua-start-result
  StartConfetti
  .result-head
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
  TermTimeline(:terms="terms" label="Seu plano, semestre a semestre")
    template(#term="{ term, index }")
      TermColumn(:name="term.name" :hours="term.hours" :count="term.count")
        ComponentChip(v-for="c in term.components" :key="c.code" :name="c.name" :code="c.code" :hours="c.workloadHours" status="planned")
        p.result-graduation(v-if="index === terms.length - 1")
          GraduationCap
          | Formatura
</template>

<style>
.gradua-start-result {
  @apply relative space-y-6;
  .result-head { @apply flex items-center gap-4; }
  .result-kicker { @apply text-xs font-semibold tracking-wide text-muted-foreground uppercase; }
  .result-sentence {
    @apply mt-1 font-heading text-xl leading-snug font-bold text-balance sm:text-2xl;
    strong { @apply text-primary; }
    .is-graduation { @apply text-highlight; }
  }
  .result-groups { @apply grid gap-4 rounded-2xl border bg-card p-4 sm:grid-cols-3; }
  .result-group-head { @apply mb-1 flex justify-between text-xs; span:last-child { @apply text-muted-foreground; } }
  .result-graduation { @apply flex items-center justify-center gap-1.5 rounded-lg bg-highlight-soft py-1.5 text-xs font-semibold text-highlight [&_svg]:size-4; }
}
</style>
