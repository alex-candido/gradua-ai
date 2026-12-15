<script setup lang="ts">
import { TriangleAlert } from '@lucide/vue'
import type { Clash, Meeting } from '~/utils/schedule'

export interface WeekGridCourse { code: string, name: string, teacher?: string | null, meetings: Meeting[] }

const props = withDefaults(defineProps<{ courses: WeekGridCourse[], clashes?: Clash[], today?: number }>(), { clashes: () => [], today: 0 })
const emit = defineEmits<{ select: [code: string] }>()

const PX_PER_HOUR = 56
const COLORS = ['sky', 'violet', 'amber', 'emerald', 'rose', 'teal', 'indigo', 'lime']

const colorOf = computed(() => new Map(props.courses.map((c, i) => [c.code, COLORS[i % COLORS.length]])))
const blocks = computed(() => props.courses.flatMap(c => c.meetings.map(m => ({ ...m, code: c.code, name: c.name, teacher: c.teacher }))))
const days = computed(() => blocks.value.some(b => b.weekday === 6) ? [1, 2, 3, 4, 5, 6] : [1, 2, 3, 4, 5])
const clashing = computed(() => new Set(props.clashes.flatMap(c => c.codes.map(code => `${c.weekday}:${code}`))))

const minutes = (t: string) => { const [h = '0', m = '0'] = t.split(':'); return Number(h) * 60 + Number(m) }
const firstHour = computed(() => Math.min(8, ...blocks.value.map(b => Math.floor(minutes(b.startsAt) / 60))))
const lastHour = computed(() => Math.max(18, ...blocks.value.map(b => Math.ceil(minutes(b.endsAt) / 60))))
const hours = computed(() => Array.from({ length: lastHour.value - firstHour.value }, (_, i) => firstHour.value + i))

// Aulas que se cruzam no mesmo dia dividem a largura da coluna.
function placed(day: number) {
  const list = blocks.value.filter(b => b.weekday === day).sort((a, b) => a.startsAt.localeCompare(b.startsAt))
  return list.map((b) => {
    const overlapping = list.filter(o => o.startsAt < b.endsAt && b.startsAt < o.endsAt)
    const lane = overlapping.indexOf(b)
    return {
      ...b,
      clash: clashing.value.has(`${day}:${b.code}`),
      style: {
        top: `${(minutes(b.startsAt) - firstHour.value * 60) / 60 * PX_PER_HOUR}px`,
        height: `${(minutes(b.endsAt) - minutes(b.startsAt)) / 60 * PX_PER_HOUR}px`,
        left: `${lane / overlapping.length * 100}%`,
        width: `${100 / overlapping.length}%`,
      },
    }
  })
}

const chosen = ref(props.today >= 1 && props.today <= 6 ? props.today : 1)
const dayList = computed(() => placed(chosen.value))
const countOn = (day: number) => blocks.value.filter(b => b.weekday === day).length
const SHORT = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb']
</script>

<template lang="pug">
.gradua-week-grid
  //- Computador: a semana inteira com a régua de horas.
  .week-desktop(:style="{ '--days': days.length }")
    .week-corner
    .week-day-head(v-for="d in days" :key="d" :class="{ 'is-today': d === today }") {{ WEEKDAYS[d - 1] }}
    .week-hours
      .week-hour(v-for="h in hours" :key="h" :style="{ height: `${PX_PER_HOUR}px` }") {{ h }}h
    .week-column(v-for="d in days" :key="d" :style="{ height: `${hours.length * PX_PER_HOUR}px` }")
      .week-line(v-for="h in hours" :key="h" :style="{ height: `${PX_PER_HOUR}px` }")
      button.week-block(
        v-for="b in placed(d)" :key="`${b.code}-${b.startsAt}`" type="button" :style="b.style"
        :class="[`is-${colorOf.get(b.code)}`, { 'is-clash': b.clash }]" @click="emit('select', b.code)")
        span.block-name {{ b.name }}
        span.block-meta {{ hourLabel(b.startsAt) }}–{{ hourLabel(b.endsAt) }}
        span.block-meta(v-if="b.room") {{ b.room }}

  //- Celular: um dia por vez.
  .week-mobile
    .week-strip(role="tablist" aria-label="Dias da semana")
      button.strip-day(
        v-for="d in days" :key="d" type="button" role="tab" :aria-selected="d === chosen"
        :class="{ 'is-today': d === today }" @click="chosen = d")
        span.strip-name {{ SHORT[d - 1] }}
        span.strip-dots
          span.strip-dot(v-for="n in Math.min(countOn(d), 4)" :key="n")
    ul.week-day-list(v-if="dayList.length")
      li(v-for="b in dayList" :key="`${b.code}-${b.startsAt}`")
        button.day-card(type="button" :class="[`is-${colorOf.get(b.code)}`, { 'is-clash': b.clash }]" @click="emit('select', b.code)")
          span.day-time {{ hourLabel(b.startsAt) }}–{{ hourLabel(b.endsAt) }}
          span.day-body
            span.block-name {{ b.name }}
            span.block-meta {{ [b.room, b.teacher].filter(Boolean).join(' · ') || b.code }}
          TriangleAlert.day-alert(v-if="b.clash" aria-label="Choque de horário")
    p.week-free(v-else) Sem aulas na {{ WEEKDAYS[chosen - 1] }}.
</template>

<style>
.gradua-week-grid {
  .week-desktop {
    @apply hidden md:grid;
    grid-template-columns: 3rem repeat(var(--days), minmax(0, 1fr));
  }
  .week-corner { @apply border-b; }
  .week-day-head {
    @apply border-b px-2 pb-2 text-center text-sm font-medium capitalize text-muted-foreground;
    &.is-today { @apply text-primary; }
  }
  .week-hours { @apply col-start-1 row-start-2; }
  .week-hour { @apply pr-2 text-right text-xs leading-none text-muted-foreground; }
  .week-column { @apply relative row-start-2 border-l; }
  .week-line { @apply border-b border-dashed border-border/60; }
  .week-block {
    @apply absolute flex flex-col overflow-hidden rounded-lg border-l-4 px-2 py-1 text-left transition-shadow hover:shadow-md;
    @apply bg-(--block-soft) border-(--block);
    &.is-clash { @apply ring-2 ring-destructive ring-offset-1; }
  }
  .block-name { @apply truncate text-xs font-semibold leading-tight; }
  .block-meta { @apply truncate text-[11px] text-muted-foreground; }

  .week-mobile { @apply flex flex-col gap-3 md:hidden; }
  .week-strip { @apply grid grid-flow-col gap-1 rounded-2xl bg-muted p-1; }
  .strip-day {
    @apply flex flex-col items-center gap-1 rounded-xl py-2 text-xs font-medium text-muted-foreground;
    &[aria-selected="true"] { @apply bg-background text-foreground shadow-sm; }
    &.is-today .strip-name { @apply text-primary; }
  }
  .strip-dots { @apply flex h-1.5 gap-0.5; }
  .strip-dot { @apply size-1.5 rounded-full bg-primary/60; }
  .week-day-list { @apply flex flex-col gap-2; }
  .day-card {
    @apply flex w-full items-center gap-3 rounded-xl border-l-4 bg-(--block-soft) border-(--block) p-3 text-left;
    &.is-clash { @apply ring-2 ring-destructive; }
  }
  .day-time { @apply w-20 shrink-0 text-sm font-semibold tabular-nums; }
  .day-body { @apply flex min-w-0 flex-1 flex-col; }
  .day-alert { @apply size-4 shrink-0 text-destructive; }
  .week-free { @apply py-6 text-center text-sm text-muted-foreground; }

  .is-sky { --block: var(--color-sky-500); --block-soft: var(--color-sky-50); }
  .is-violet { --block: var(--color-violet-500); --block-soft: var(--color-violet-50); }
  .is-amber { --block: var(--color-amber-500); --block-soft: var(--color-amber-50); }
  .is-emerald { --block: var(--color-emerald-500); --block-soft: var(--color-emerald-50); }
  .is-rose { --block: var(--color-rose-500); --block-soft: var(--color-rose-50); }
  .is-teal { --block: var(--color-teal-500); --block-soft: var(--color-teal-50); }
  .is-indigo { --block: var(--color-indigo-500); --block-soft: var(--color-indigo-50); }
  .is-lime { --block: var(--color-lime-500); --block-soft: var(--color-lime-50); }
}
</style>
