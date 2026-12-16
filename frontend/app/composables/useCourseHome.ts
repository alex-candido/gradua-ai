import { useLocalStorage, useSessionStorage } from '@vueuse/core'
import { storeToRefs } from 'pinia'
import type { ChipStatus } from '~/components/domain/ComponentChip.vue'
import type { FirstStep } from '~/components/domain/FirstSteps.vue'
import type { SwitcherCourse } from '~/components/domain/CourseSwitcher.vue'

export interface HomeChip { code: string, name: string, hours: number, status: ChipStatus }
export interface HomeTerm {
  key: string, name: string, hours: number, count: number, when: 'past' | 'current' | 'future', chips: HomeChip[]
  cycle?: { status: string, action: 'results' | 'enroll' | 'correct' | null }
}

export function useCourseHome() {
  const store = usePlanStore()
  const { plan, detail, plans, curriculum, status } = storeToRefs(store)
  const route = useRoute()
  const id = computed(() => String(route.params.id ?? ''))
  const { me } = useAuth()
  const now = currentTerm()

  // O curso aberto é o da URL; id que não é do aluno (ou de curso encerrado) volta para /app.
  onMounted(() => store.open(id.value))
  watch(id, (now) => { if (now) store.open(now) })
  watch(status, (s) => { if (s === 'missing') navigateTo('/app', { replace: true }) })

  const course = computed(() => curriculum.value?.course)
  const total = computed(() => plan.value?.progress.total)
  const percentDone = computed(() => total.value ? percent(total.value.doneHours, total.value.requiredHours) : 0)
  const graduation = computed(() => plan.value?.graduation ?? plan.value?.terms.at(-1)?.label ?? '')
  const remaining = computed(() => plan.value?.terms.length ?? 0)
  const semester = computed(() => detail.value?.entry ? semesterNumber(detail.value.entry) : 0)
  const next = computed(() => plan.value?.terms[0])

  const stats = computed(() => [
    { key: 'done', label: 'Do curso feito', value: `${percentDone.value}%`, hint: total.value ? `${total.value.doneHours} de ${total.value.requiredHours} h` : '' },
    { key: 'graduation', label: 'Formatura prevista', value: graduation.value, hint: `${semester.value}º semestre agora (${now})`, highlight: true },
    { key: 'remaining', label: 'Semestres que faltam', value: String(remaining.value), hint: `até ${plan.value?.maxHoursPerTerm ?? 0} h por semestre` },
    { key: 'next', label: `Próximo semestre${next.value ? ` (${next.value.label})` : ''}`, value: next.value ? `${next.value.hours} h` : '—', hint: next.value ? `${next.value.components.length} cadeiras` : '' },
  ])

  const showAllDone = ref(false)
  const DONE_PREVIEW = 4
  const hiddenDone = computed(() => showAllDone.value ? 0 : Math.max(0, (plan.value?.completed.length ?? 0) - DONE_PREVIEW))

  const terms = computed<HomeTerm[]>(() => {
    if (!plan.value) return []
    const cycle = detail.value?.cycle
    const passedInCycle = new Set((cycle?.terms ?? []).flatMap(t => t.components.filter(c => c.result === 'passed').map(c => c.code)))
    const completed = plan.value.completed.filter(c => !passedInCycle.has(c.code))
    const past: HomeTerm[] = completed.length
      ? [{
          key: 'done', name: 'Já feitas', when: 'past', count: completed.length,
          hours: completed.reduce((n, c) => n + c.completedHours, 0),
          chips: (showAllDone.value ? completed : completed.slice(0, DONE_PREVIEW)).map(c => ({ code: c.code, name: c.name, hours: c.completedHours, status: 'done' as const })),
        }]
      : []
    const hoursOf = (code: string, given: number | null) => given ?? curriculum.value?.components.find(c => c.code === code)?.hours ?? 0
    const cycleTerms: HomeTerm[] = (cycle?.terms ?? []).map(t => ({
      key: `cycle-${t.term}`, name: t.term, when: t.status === 'in_progress' ? 'current' as const : 'past' as const,
      count: t.components.length, hours: t.components.reduce((n, c) => n + hoursOf(c.code, c.hours), 0),
      chips: t.components.map(c => ({ code: c.code, name: c.name, hours: hoursOf(c.code, c.hours), status: CHIP_OF_RESULT[c.result ?? ''] ?? 'current' })),
      cycle: {
        status: CYCLE_STATUS[t.status] ?? '',
        action: t.status === 'completed' ? 'correct' as const
          : t.status === 'in_progress' ? (cycle?.pending === 'results' && cycle.pendingTerm === t.term ? 'results' as const : 'enroll' as const)
            : null,
      },
    }))
    return [...past, ...cycleTerms, ...plan.value.terms.map(t => ({
      key: t.label, name: t.label, when: 'future' as const, count: t.components.length, hours: t.hours,
      chips: t.components.map(c => ({ code: c.code, name: c.name, hours: c.workloadHours, status: 'planned' as const })),
    }))]
  })

  // Primeiros passos, por plano: o que já foi visto e se o cartão foi fechado.
  const seen = useLocalStorage<Record<string, { next?: boolean, closed?: boolean }>>('gradua.first-steps', {})
  const seenHere = computed(() => (detail.value && seen.value[detail.value.id]) || {})
  function mark(key: 'next' | 'closed') {
    if (detail.value) seen.value = { ...seen.value, [detail.value.id]: { ...seenHere.value, [key]: true } }
  }
  const firstSteps = computed<FirstStep[]>(() => {
    if (!detail.value) return []
    const steps: FirstStep[] = [
      { key: 'next', title: `Confira o próximo semestre${next.value ? ` (${next.value.label})` : ''}`, text: 'Veja se as cadeiras sugeridas fazem sentido para você.', done: !!seenHere.value.next, action: 'Ver' },
    ]
    if (curriculum.value?.tracks.length) {
      steps.push({ key: 'track', title: 'Escolha a sua trilha', text: 'O plano passa a priorizar as optativas dela.', done: !!detail.value.track, action: 'Escolher' })
    }
    if (me.value) {
      steps.push({ key: 'email', title: 'Confirme o seu e-mail', text: `Mandamos um link para ${me.value.email}. Sem confirmar, não dá para recuperar a conta.`, done: me.value.emailVerified, action: 'Reenviar' })
    }
    return steps
  })
  // No cenário não: os passos são do plano principal.
  const showFirstSteps = computed(() => detail.value?.kind !== 'scenario' && !seenHere.value.closed && firstSteps.value.some(s => !s.done))

  const switcherCourses = computed<SwitcherCourse[]>(() => plans.value.map(p => ({
    id: p.id, name: p.courseName, institution: p.institution, curriculum: p.curriculum, percent: p.percentDone,
  })))

  const dismissed = useSessionStorage<string[]>('gradua.dismissed-tasks', [])
  // O lembrete do ciclo volta 3 dias depois de "Agora não", até a aluna responder.
  const snoozed = useLocalStorage<Record<string, number>>('gradua.cycle-snooze', {})
  const cycleKey = computed(() => {
    const c = detail.value?.cycle
    return c?.pending ? `${detail.value?.id}:${c.pending}:${c.pendingTerm}` : ''
  })
  const dismissTask = (kind: string) => {
    if (kind === 'enroll' || kind === 'results') snoozed.value = { ...snoozed.value, [cycleKey.value]: Date.now() + SNOOZE_MS }
    else dismissed.value = [...dismissed.value, kind]
  }

  const task = computed(() => {
    const cycle = detail.value?.cycle
    if (cycle?.pending === 'results' && cycle.pendingTerm && (snoozed.value[cycleKey.value] ?? 0) < Date.now()) {
      const term = cycle.terms.find(t => t.term === cycle.pendingTerm)
      const endsOn = term?.endsOn ?? cycle.current.endsOn
      const ended = endsOn < today()
      const when = `${dayMonth(endsOn)}${term?.approximate ?? cycle.current.approximate ? ' (data aproximada)' : ''}`
      return {
        title: `Como foi ${cycle.pendingTerm}?`,
        text: `O semestre ${ended ? 'terminou' : 'termina'} em ${when}. Conte como foi cada cadeira para o plano seguir dali.`,
        action: 'Contar como foi', kind: 'results' as const,
      }
    }
    if (cycle?.pending === 'enroll' && cycle.pendingTerm && (snoozed.value[cycleKey.value] ?? 0) < Date.now()) {
      const startsOn = cycle.current.startsOn
      const started = startsOn <= today()
      const when = `${dayMonth(startsOn)}${cycle.current.approximate ? ' (data aproximada)' : ''}`
      return {
        title: `Confirme sua matrícula de ${cycle.pendingTerm}`,
        text: `As aulas ${started ? 'começaram' : 'começam'} em ${when}. Diga em que você se matriculou para o plano seguir dali.`,
        action: 'Confirmar matrícula', kind: 'enroll' as const,
      }
    }
    if (me.value && !me.value.emailVerified && detail.value?.kind !== 'scenario' && !showFirstSteps.value && !dismissed.value.includes('email')) {
      return { title: 'Confirme o seu e-mail', text: `Mandamos um link para ${me.value.email}. Sem confirmar, não dá para recuperar a conta.`, action: 'Reenviar e-mail', kind: 'email' as const }
    }
    if (plan.value?.unplanned.length && !dismissed.value.includes('pace')) {
      const n = plan.value.unplanned.length
      return { title: `${n} ${n === 1 ? 'cadeira ficou' : 'cadeiras ficaram'} fora do plano`, text: 'Elas não couberam nos semestres com o limite atual de horas. Ajuste o ritmo para encaixar.', action: 'Ajustar o ritmo', kind: 'pace' as const }
    }
    return null
  })

  return { id, status, detail, firstSteps, showFirstSteps, markSeen: mark, switcherCourses, plan, course, stats, terms, task, percentDone, showAllDone, hiddenDone, dismissTask, reload: () => store.open(id.value) }
}

const SNOOZE_MS = 3 * 24 * 60 * 60 * 1000

function today() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

function dayMonth(iso: string) {
  const [, month, day] = iso.split('-')
  return `${day}/${month}`
}

const CHIP_OF_RESULT: Record<string, ChipStatus> = { passed: 'done', failed: 'failed', withdrawn: 'withdrawn' }
const CYCLE_STATUS: Record<string, string> = { in_progress: 'em curso', completed: 'concluído', locked: 'trancado' }
