import type { CurriculumDetail, CurriculumItem } from '~/types/gradua'

export async function useCoursePage() {
  const route = useRoute()
  const router = useRouter()
  const event = useRequestEvent()
  const institutionSlug = route.params.slug as string
  const courseSlug = route.params.course as string
  const code = computed(() => (typeof route.query.curriculum === 'string' ? route.query.curriculum : '') || undefined)
  const { fetchCurriculum } = useCurricula()

  // Estrutura inexistente na URL abre a atual, com aviso.
  async function load(): Promise<{ detail: CurriculumDetail, missing: string | null }> {
    try {
      return { detail: await fetchCurriculum(courseSlug, code.value), missing: null }
    }
    catch (e) {
      if (!code.value || (e as { statusCode?: number }).statusCode !== 404) throw e
      return { detail: await fetchCurriculum(courseSlug), missing: code.value }
    }
  }
  const request = useAsyncData(`course:${courseSlug}`, load, { watch: [code] })
  const { data, status, error, refresh } = request
  const notFound = computed(() => error.value?.statusCode === 404)

  const detail = computed(() => data.value?.detail ?? null)
  const course = computed(() => detail.value?.course ?? null)
  const items = computed(() => detail.value?.components ?? [])
  const byCode = computed(() => new Map(items.value.map(i => [i.code, i])))

  const mandatory = computed(() => items.value.filter(i => i.mandatory && !i.activity))
  const electives = computed(() => items.value.filter(i => !i.mandatory && !i.activity).sort((a, b) => a.name.localeCompare(b.name, 'pt-BR')))
  const activities = computed(() => items.value.filter(i => i.activity))
  // Todos os semestres do curso: obrigatórias e atividades de cada um, e quantas optativas o curso sugere ali.
  const terms = computed(() => {
    const last = Math.max(detail.value?.standardSemesters ?? 0, ...items.value.map(i => i.suggestedTerm ?? 0))
    return Array.from({ length: last }, (_, k) => k + 1).map((n) => {
      const list = items.value.filter(i => i.suggestedTerm === n && (i.mandatory || i.activity))
      return {
        key: `term-${n}`, name: `${n}º semestre`, count: list.length, hours: list.reduce((h, i) => h + i.hours, 0), items: list,
        electives: electives.value.filter(i => i.suggestedTerm === n).length,
      }
    })
  })

  const facts = computed(() => {
    const d = detail.value
    if (!d) return []
    return [
      { key: 'semesters', label: 'Semestres', value: String(d.standardSemesters), hint: d.maxSemesters > d.standardSemesters ? `até ${d.maxSemesters} no máximo` : 'duração prevista' },
      { key: 'hours', label: 'Carga total', value: hours(d.limits.totalMinHours), hint: 'para se formar' },
      { key: 'mandatory', label: 'Obrigatórias', value: String(mandatory.value.length), hint: hours(d.limits.mandatoryHours) },
      { key: 'electives', label: 'Optativas', value: hours(d.limits.electiveMinHours), hint: `entre ${electives.value.length} cadeiras` },
    ]
  })

  const electiveQuery = ref('')
  const filteredElectives = computed(() => {
    const q = plain(electiveQuery.value.trim())
    return q ? electives.value.filter(i => plain(i.name).includes(q) || plain(i.code).includes(q)) : electives.value
  })
  const electiveLimit = ref(24)
  watch(electiveQuery, () => { electiveLimit.value = 24 })
  const visibleElectives = computed(() => filteredElectives.value.slice(0, electiveLimit.value))
  const moreElectives = () => { electiveLimit.value += 48 }
  const tracks = computed(() => (detail.value?.tracks ?? []).map(t => ({
    ...t, items: t.components.map(c => byCode.value.get(c)).filter((i): i is CurriculumItem => !!i),
  })))
  const suggestedCount = computed(() => items.value.filter(i => i.suggestedPrerequisites.length).length)

  const selectedCode = ref<string | null>(null)
  const sheetOpen = computed({ get: () => !!selectedCode.value, set: (v) => { if (!v) selectedCode.value = null } })
  const linked = (codes: string[]) => codes.map(c => ({ code: c, name: byCode.value.get(c)?.name ?? c }))
  const selected = computed(() => {
    const item = selectedCode.value ? byCode.value.get(selectedCode.value) : undefined
    if (!item) return null
    return {
      item: { code: item.code, name: item.name, hours: item.hours, badge: badgeOf(item) },
      requires: linked(item.prerequisites),
      suggested: linked(item.suggestedPrerequisites),
      unlocks: linked(items.value.filter(i => i.prerequisites.includes(item.code) || i.suggestedPrerequisites.includes(item.code)).map(i => i.code)),
    }
  })
  const requiresLine = (item: CurriculumItem) => item.prerequisites.length
    ? `Exige: ${item.prerequisites.map(c => byCode.value.get(c)?.name ?? c).join(', ')}`
    : ''

  function selectCurriculum(next: string) {
    const current = detail.value?.curricula.find(c => c.current)?.code
    router.replace({ query: { ...route.query, curriculum: next === current ? undefined : next } })
  }

  const planLink = computed(() => ({
    path: '/app/start',
    query: { institution: institutionSlug, course: courseSlug, curriculum: detail.value?.code },
  }))

  await request
  if (notFound.value && event) setResponseStatus(event, 404)

  return {
    institutionSlug, detail, course, status, notFound, failed: computed(() => !!error.value && !notFound.value), refresh,
    missing: computed(() => data.value?.missing ?? null), terms, facts, electiveQuery, filteredElectives, visibleElectives, moreElectives, electives, activities,
    tracks, suggestedCount, selectedCode, sheetOpen, selected, requiresLine, selectCurriculum, planLink,
  }
}

function badgeOf(item: CurriculumItem) {
  if (item.activity) return item.kind
  if (item.mandatory) return item.suggestedTerm ? `Obrigatória · ${item.suggestedTerm}º semestre` : 'Obrigatória'
  return 'Optativa'
}
