import { useIntervalFn, usePreferredReducedMotion } from '@vueuse/core'
import type { CatalogVersion, InstitutionSummary } from '~/types/gradua'

export function useLandingInstitutions() {
  const { fetchInstitutions } = useInstitutions()
  const { data, status } = useAsyncData('landing-institutions', fetchInstitutions, {
    default: () => [] as InstitutionSummary[],
  })
  const loading = computed(() => status.value === 'pending')
  return { institutions: data, loading }
}

export function useLandingSearch(institutions: Ref<InstitutionSummary[]>) {
  const query = ref('')
  const open = ref(false)
  const results = computed(() => {
    const q = plain(query.value.trim())
    if (!q) return institutions.value.slice(0, 5)
    return institutions.value.filter(i => plain(`${i.acronym} ${i.name} ${i.city} ${i.state}`).includes(q)).slice(0, 6)
  })
  const popular = computed(() => institutions.value.slice(0, 4))

  function go(slug?: string) {
    open.value = false
    const target = slug ?? results.value[0]?.slug
    navigateTo(target ? `/institutions/${target}` : { path: '/institutions', query: { q: query.value || undefined } })
  }

  return { query, open, results, popular, go }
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
