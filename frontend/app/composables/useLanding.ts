import { useIntervalFn, usePreferredReducedMotion, watchDebounced } from '@vueuse/core'
import type { CatalogVersion, InstitutionSummary } from '~/types/gradua'

export function useLandingInstitutions() {
  const { fetchInstitutions } = useInstitutions()
  const { data, status } = useAsyncData('landing-institutions', fetchInstitutions, {
    default: () => [] as InstitutionSummary[],
  })
  const loading = computed(() => status.value === 'pending')
  return { institutions: data, loading }
}

export interface LandingSearchItem {
  id: string
  kind: 'institution' | 'course'
  mark: string
  name: string
  meta: string
  to: string
}

interface CourseHit { slug: string, name: string, institutionAcronym: string, campusName: string }

export function useLandingSearch(institutions: Ref<InstitutionSummary[]>) {
  const query = ref('')
  const open = ref(false)
  const active = ref(-1)
  const courses = ref<CourseHit[]>([])
  const searching = ref(false)
  const term = computed(() => plain(query.value.trim()))

  const institutionItems = computed<LandingSearchItem[]>(() => {
    const list = term.value
      ? institutions.value.filter(i => plain(`${i.acronym} ${i.name} ${i.city} ${i.state}`).includes(term.value))
      : institutions.value
    return list.slice(0, term.value ? 4 : 5).map(i => ({
      id: `i-${i.slug}`, kind: 'institution', mark: i.acronym, name: i.name,
      meta: `${i.city}, ${i.state} · ${i.courseCount} cursos`, to: `/institutions/${i.slug}`,
    }))
  })

  const courseItems = computed<LandingSearchItem[]>(() => {
    if (term.value.length < 2) return []
    const slugByAcronym = new Map(institutions.value.map(i => [i.acronym, i.slug]))
    return courses.value.flatMap((c) => {
      const institution = slugByAcronym.get(c.institutionAcronym)
      return institution
        ? [{ id: `c-${c.slug}`, kind: 'course' as const, mark: c.institutionAcronym, name: c.name,
            meta: `${c.institutionAcronym} · ${c.campusName}`, to: `/institutions/${institution}/courses/${c.slug}` }]
        : []
    }).slice(0, 5)
  })

  const items = computed(() => [...institutionItems.value, ...courseItems.value])

  watchDebounced(term, async (q) => {
    active.value = -1
    if (q.length < 2) { courses.value = []; return }
    searching.value = true
    try {
      courses.value = await $fetch<CourseHit[]>('/api/v1/courses', { query: { q } })
    }
    catch {
      courses.value = []
    }
    finally {
      searching.value = false
    }
  }, { debounce: 200 })

  watch(term, () => { active.value = -1 })

  function move(step: number) {
    open.value = true
    const n = items.value.length
    if (!n) return
    active.value = (active.value + step + n) % n
  }

  function go(item?: LandingSearchItem) {
    const target = item ?? items.value[active.value] ?? items.value[0]
    open.value = false
    navigateTo(target ? target.to : { path: '/', hash: '#universidades' })
  }

  function clear() {
    query.value = ''
    courses.value = []
    active.value = -1
  }

  return { query, open, active, items, institutionItems, courseItems, searching, move, go, clear }
}

export function useInstitutionGrid(institutions: Ref<InstitutionSummary[]>) {
  const state = ref('all')
  const states = computed(() => {
    const counts = new Map<string, number>()
    for (const i of institutions.value) counts.set(i.state, (counts.get(i.state) ?? 0) + 1)
    return [...counts.entries()].sort((a, b) => b[1] - a[1]).map(([uf]) => uf)
  })
  const shown = computed(() => institutions.value.filter(i => state.value === 'all' || i.state === state.value))
  const totalCourses = computed(() => institutions.value.reduce((n, i) => n + i.courseCount, 0))
  return { state, states, shown, totalCourses }
}

export function useTutorial(stepCount: number, everyMs = 6000) {
  const active = ref(0)
  const paused = ref(false)
  const elapsed = ref(0)
  const tick = 100
  const reduced = usePreferredReducedMotion()

  const { pause, resume } = useIntervalFn(() => {
    if (paused.value || reduced.value === 'reduce') return
    elapsed.value += tick
    if (elapsed.value >= everyMs) next()
  }, tick)

  function select(i: number) {
    active.value = i
    elapsed.value = 0
  }
  const next = () => select((active.value + 1) % stepCount)
  const progress = computed(() => Math.min(100, (elapsed.value / everyMs) * 100))

  onBeforeUnmount(pause)
  return { active, paused, progress, select, resume }
}

export function useTrustFacts(institutions: Ref<InstitutionSummary[]>) {
  const { mock } = useRuntimeConfig().public
  const { data: catalog } = useAsyncData('landing-catalog', () => mock
    ? Promise.resolve({ version: 'v2026.12' } as CatalogVersion)
    : $fetch<CatalogVersion | null>('/api/v1/public/catalog').catch(() => null))
  const facts = computed(() => [
    { value: String(institutions.value.length), label: 'universidades' },
    { value: institutions.value.reduce((n, i) => n + i.courseCount, 0).toLocaleString('pt-BR'), label: 'cursos' },
    { value: catalog.value?.version ?? '—', label: 'versão do catálogo oficial' },
    { value: 'R$ 0', label: 'gratuito e com dados abertos' },
  ])
  return { facts }
}
