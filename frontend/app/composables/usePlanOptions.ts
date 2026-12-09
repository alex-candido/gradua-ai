import type { PlanOptionsQuery } from '~/types/gradua'

type Option = 'track' | 'hours' | 'courses'
type Adjustment = 'skip' | 'add'

export function usePlanOptions() {
  const route = useRoute()
  const router = useRouter()

  const options = computed<PlanOptionsQuery>(() => ({
    track: str(route.query.track), hours: str(route.query.hours), courses: str(route.query.courses),
    skip: toArray(route.query.skip), add: toArray(route.query.add),
  }))

  function update(name: Option, value: string) {
    router.replace({ query: { ...route.query, [name]: value || undefined } })
  }

  const others = (kind: Adjustment, code: string) =>
    toArray(route.query[kind]).filter(v => !v.startsWith(`${code}-`))

  const deferTo = (code: string, term: number) => ({
    query: {
      ...route.query,
      add: others('add', code),
      skip: [...toArray(route.query.skip), `${code}-${term}`],
    },
  })
  const addTo = (code: string, term: number) => ({
    query: {
      ...route.query,
      skip: others('skip', code),
      add: [...others('add', code), `${code}-${term}`],
    },
  })
  const undoTo = (kind: Adjustment, value: string) => ({
    query: { ...route.query, [kind]: toArray(route.query[kind]).filter(v => v !== value) },
  })
  const undoAllTo = computed(() => ({ query: { ...route.query, skip: undefined, add: undefined } }))

  return { options, update, deferTo, addTo, undoTo, undoAllTo }
}

const str = (v: unknown) => (typeof v === 'string' && v !== '' ? v : undefined)
