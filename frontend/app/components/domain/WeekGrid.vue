<script setup lang="ts">
import { TriangleAlert } from '@lucide/vue'
import type { Clash, Meeting } from '~/utils/schedule'

export interface WeekGridCourse { code: string, name: string, teacher?: string | null, meetings: Meeting[] }
export interface WeekGridNow { weekday: number, time: string }

const props = withDefaults(defineProps<{
  courses: WeekGridCourse[]
  clashes?: Clash[]
  now?: WeekGridNow | null
  // Segunda-feira da semana mostrada (aaaa-mm-dd), para o número do dia no cabeçalho.
  monday?: string | null
}>(), { clashes: () => [], now: null, monday: null })
const emit = defineEmits<{ select: [code: string] }>()

const PX_PER_HOUR = 64
const COLORS = ['teal', 'orange', 'sky', 'violet', 'emerald', 'rose', 'amber', 'indigo']
const SHORT = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb']

const colorOf = computed(() => new Map(props.courses.map((c, i) => [c.code, COLORS[i % COLORS.length]])))
const blocks = computed(() => props.courses.flatMap(c => c.meetings.map(m => ({ ...m, code: c.code, name: c.name, teacher: c.teacher }))))
const days = computed(() => blocks.value.some(b => b.weekday === 6) ? [1, 2, 3, 4, 5, 6] : [1, 2, 3, 4, 5])
const clashing = computed(() => new Set(props.clashes.flatMap(c => c.codes.map(code => `${c.weekday}:${code}`))))

const minutes = (t: string) => { const [h = '0', m = '0'] = t.split(':'); return Number(h) * 60 + Number(m) }
// A régua começa uma hora antes da primeira aula e termina uma depois da última.
const firstHour = computed(() => blocks.value.length ? Math.max(0, Math.floor(Math.min(...blocks.value.map(b => minutes(b.startsAt))) / 60) - 1) : 8)
const lastHour = computed(() => blocks.value.length ? Math.min(24, Math.ceil(Math.max(...blocks.value.map(b => minutes(b.endsAt))) / 60) + 1) : 18)
const hours = computed(() => Array.from({ length: lastHour.value - firstHour.value }, (_, i) => firstHour.value + i))
const top = (time: string) => (minutes(time) - firstHour.value * 60) / 60 * PX_PER_HOUR

const isNow = (b: Meeting) => !!props.now && props.now.weekday === b.weekday && b.startsAt <= props.now.time && props.now.time < b.endsAt
const nowLine = computed(() => {
  const n = props.now
  if (!n || minutes(n.time) < firstHour.value * 60 || minutes(n.time) > lastHour.value * 60) return null
  return { weekday: n.weekday, top: `${top(n.time)}px` }
})

// Aulas que se cruzam no mesmo dia dividem a largura da coluna.
function placed(day: number) {
  const list = blocks.value.filter(b => b.weekday === day).sort((a, b) => a.startsAt.localeCompare(b.startsAt))
  return list.map((b) => {
    const overlapping = list.filter(o => o.startsAt < b.endsAt && b.startsAt < o.endsAt)
    const lane = overlapping.indexOf(b)
    const height = (minutes(b.endsAt) - minutes(b.startsAt)) / 60 * PX_PER_HOUR
    return {
      ...b,
      clash: clashing.value.has(`${day}:${b.code}`),
      now: isNow(b),
      tall: height >= PX_PER_HOUR * 1.5,
      style: {
        top: `${top(b.startsAt) + 1}px`,
        height: `${height - 2}px`,
        left: `calc(${lane / overlapping.length * 100}% + 3px)`,
        width: `calc(${100 / overlapping.length}% - 6px)`,
      },
    }
  })
}

function dayNumber(day: number) {
  if (!props.monday) return null
  const date = new Date(`${props.monday}T12:00:00`)
  date.setDate(date.getDate() + day - 1)
  return date.getDate()
}

const chosen = ref(props.now && props.now.weekday >= 1 && props.now.weekday <= 6 ? props.now.weekday : 1)
const dayList = computed(() => placed(chosen.value))
const dotsOn = (day: number) => blocks.value.filter(b => b.weekday === day).slice(0, 4).map(b => colorOf.value.get(b.code))
</script>

<template lang="pug">
.gradua-week-grid
  //- Computador: a semana inteira com a régua de horas.
  .week-desktop(:style="{ '--days': days.length }")
    .grid-head
      .week-gutter
      .week-day-head(v-for="d in days" :key="d" :class="{ 'is-today': d === now?.weekday }")
        span.head-name {{ SHORT[d - 1] }}
        span.head-date(v-if="dayNumber(d)") {{ dayNumber(d) }}
    .grid-body
      .week-hours
        .week-hour(v-for="h in hours" :key="h" :style="{ height: `${PX_PER_HOUR}px` }")
          span(v-if="h !== firstHour") {{ h }}h
      .week-column(
        v-for="d in days" :key="d" :class="{ 'is-today': d === now?.weekday }"
        :style="{ height: `${hours.length * PX_PER_HOUR}px` }")
        .week-line(v-for="h in hours" :key="h" :style="{ height: `${PX_PER_HOUR}px` }")
        button.week-block(
          v-for="b in placed(d)" :key="`${b.code}-${b.startsAt}`" type="button" :style="b.style"
          :class="[`is-${colorOf.get(b.code)}`, { 'is-clash': b.clash }]"
          :aria-label="`${b.name}, ${WEEKDAYS[d - 1]}, ${hourLabel(b.startsAt)} às ${hourLabel(b.endsAt)}${b.clash ? ', choque de horário' : ''}`"
          @click="emit('select', b.code)")
          span.block-top
            span.block-name {{ b.name }}
            TriangleAlert.block-alert(v-if="b.clash" aria-hidden="true")
            span.block-now(v-else-if="b.now") Agora
          span.block-time {{ hourLabel(b.startsAt) }}–{{ hourLabel(b.endsAt) }}
          span.block-meta(v-if="b.tall && (b.room || b.teacher)") {{ [b.room, b.teacher].filter(Boolean).join(' · ') }}
        .week-now(v-if="nowLine && nowLine.weekday === d" :style="{ top: nowLine.top }" aria-hidden="true")

  //- Celular: um dia por vez.
  .week-mobile
    .week-strip(role="tablist" aria-label="Dias da semana")
      button.strip-day(
        v-for="d in days" :key="d" type="button" role="tab" :aria-selected="d === chosen"
        :class="{ 'is-today': d === now?.weekday }" @click="chosen = d")
        span.strip-name {{ SHORT[d - 1] }}
        span.strip-date {{ dayNumber(d) ?? '' }}
        span.strip-dots
          span.strip-dot(v-for="(c, i) in dotsOn(d)" :key="i" :class="`is-${c}`")
    ul.week-day-list(v-if="dayList.length")
      li(v-for="b in dayList" :key="`${b.code}-${b.startsAt}`")
        button.day-card(type="button" :class="[`is-${colorOf.get(b.code)}`, { 'is-clash': b.clash }]" @click="emit('select', b.code)")
          span.day-time
            span.day-start {{ hourLabel(b.startsAt) }}
            span.day-end {{ hourLabel(b.endsAt) }}
          span.day-bar
          span.day-body
            span.block-name {{ b.name }}
            span.block-meta {{ [b.room, b.teacher].filter(Boolean).join(' · ') || b.code }}
          TriangleAlert.block-alert(v-if="b.clash" aria-label="Choque de horário")
          span.block-now(v-else-if="b.now") Agora
    p.week-free(v-else) Sem aulas na {{ WEEKDAYS[chosen - 1] }}.
</template>

<style>
.gradua-week-grid {
  .week-desktop { @apply hidden overflow-hidden rounded-2xl border bg-card md:block; }
  .grid-head, .grid-body {
    @apply grid;
    grid-template-columns: 3.5rem repeat(var(--days), minmax(0, 1fr));
  }
  .grid-head { @apply border-b; }
  .week-gutter { @apply border-r; }
  .week-day-head {
    @apply flex items-center justify-center gap-1.5 border-r py-3 text-sm text-muted-foreground last:border-r-0;
    &.is-today { @apply text-foreground; }
    &.is-today .head-date { @apply bg-primary text-primary-foreground; }
  }
  .head-name { @apply font-medium; }
  .head-date { @apply grid size-7 place-items-center rounded-full font-heading text-sm font-semibold tabular-nums; }

  .week-hours { @apply border-r; }
  .week-hour {
    @apply relative;
    span { @apply absolute right-2 -top-2 text-[11px] tabular-nums text-muted-foreground; }
  }
  .week-column {
    @apply relative border-r last:border-r-0;
    &.is-today { @apply bg-primary/[0.03]; }
  }
  .week-line { @apply border-b border-border/70 last:border-b-0; }

  .week-block {
    @apply absolute flex flex-col items-start gap-0.5 overflow-hidden rounded-md border px-2 py-1.5 text-left;
    @apply transition-shadow hover:z-10 hover:shadow-md focus-visible:z-10 focus-visible:outline-2 focus-visible:outline-ring;
    background: color-mix(in oklab, var(--block) 10%, var(--color-card));
    border-color: color-mix(in oklab, var(--block) 30%, transparent);
    color: color-mix(in oklab, var(--block) 70%, black);
    &.is-clash { @apply border-dashed border-destructive; }
  }
  .block-top { @apply flex w-full items-start justify-between gap-1; }
  .block-name { @apply line-clamp-3 hyphens-auto text-xs font-semibold leading-tight; }
  .block-time { @apply text-[11px] tabular-nums opacity-80; }
  .block-meta { @apply max-w-full truncate text-[11px] text-muted-foreground; }
  .block-alert { @apply size-3.5 shrink-0 text-destructive; }
  .block-now { @apply shrink-0 rounded-full bg-primary px-1.5 py-px text-[10px] font-semibold text-primary-foreground; }
  .week-now {
    @apply pointer-events-none absolute inset-x-0 z-20 h-px bg-destructive;
    &::before { @apply absolute -left-1 -top-1 size-2 rounded-full bg-destructive; content: ''; }
  }

  .week-mobile { @apply flex flex-col gap-3 md:hidden; }
  .week-strip { @apply grid grid-flow-col gap-1 rounded-2xl border bg-card p-1.5; }
  .strip-day {
    @apply flex flex-col items-center gap-0.5 rounded-xl py-2 text-muted-foreground;
    &[aria-selected="true"] { @apply bg-primary text-primary-foreground; }
    &[aria-selected="true"] .strip-dot { @apply bg-primary-foreground; }
    &.is-today:not([aria-selected="true"]) .strip-date { @apply text-primary; }
  }
  .strip-name { @apply text-[11px] font-medium; }
  .strip-date { @apply h-5 font-heading text-base font-semibold tabular-nums; }
  .strip-dots { @apply flex h-1.5 gap-0.5; }
  .strip-dot { @apply size-1.5 rounded-full bg-(--block); }
  .week-day-list { @apply flex flex-col gap-2; }
  .day-card {
    @apply flex w-full items-center gap-3 rounded-xl border bg-card p-3 text-left;
    &.is-clash { @apply border-dashed border-destructive; }
  }
  .day-time { @apply flex w-12 shrink-0 flex-col tabular-nums; }
  .day-start { @apply text-sm font-semibold; }
  .day-end { @apply text-xs text-muted-foreground; }
  .day-bar { @apply w-1 self-stretch rounded-full bg-(--block); }
  .day-body { @apply flex min-w-0 flex-1 flex-col gap-0.5; }
  .day-body .block-name { @apply text-sm; }
  .week-free { @apply rounded-xl border border-dashed py-8 text-center text-sm text-muted-foreground; }

  .is-teal { --block: var(--color-teal-600); }
  .is-orange { --block: var(--color-orange-500); }
  .is-sky { --block: var(--color-sky-600); }
  .is-violet { --block: var(--color-violet-600); }
  .is-emerald { --block: var(--color-emerald-600); }
  .is-rose { --block: var(--color-rose-600); }
  .is-amber { --block: var(--color-amber-600); }
  .is-indigo { --block: var(--color-indigo-600); }
}
</style>
