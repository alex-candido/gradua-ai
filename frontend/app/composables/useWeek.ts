import { storeToRefs } from 'pinia'
import type { Week } from '~/types/gradua'

// Minha semana (B2): a semana do plano aberto, recarregada junto com o plano.
export function useWeek() {
  const route = useRoute()
  const store = usePlanStore()
  const { detail } = storeToRefs(store)
  const api = useApi()
  const id = computed(() => String(route.params.id ?? ''))
  const week = ref<Week | null>(null)
  const status = ref<'loading' | 'ready' | 'error'>('loading')

  async function load() {
    try {
      week.value = await api<Week>(`/api/v1/me/plans/${id.value}/week`)
      status.value = 'ready'
    }
    catch {
      status.value = 'error'
    }
  }

  // O plano é aberto pelo useCourseHome, na mesma página.
  onMounted(load)
  watch(id, () => { status.value = 'loading'; load() })
  // A matrícula feita na folha refaz o plano: a semana acompanha.
  watch(() => detail.value?.cycle, () => { if (status.value === 'ready') load() })

  const pending = computed(() => week.value?.mode === 'week' ? week.value.courses.filter(c => !c.meetings.length) : [])
  const hasMeetings = computed(() => !!week.value?.courses.some(c => c.meetings.length))
  const today = computed(() => {
    const d = new Date().getDay()
    return d === 0 ? 0 : d
  })
  const clashText = computed(() => (week.value?.clashes ?? []).map((c) => {
    const names = c.codes.map(code => week.value?.courses.find(x => x.code === code)?.name ?? code)
    return `${names.join(' e ')} se chocam na ${WEEKDAYS[c.weekday - 1]}, ${hourLabel(c.startsAt)}–${hourLabel(c.endsAt)}`
  }))

  return { id, week, status, pending, hasMeetings, today, clashText, reload: load }
}
