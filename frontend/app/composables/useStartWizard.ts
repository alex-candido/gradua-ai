import { refDebounced, useSessionStorage } from '@vueuse/core'
import type { CourseCard, CurriculumDetail, CurriculumItem, InstitutionDetail, InstitutionSummary, PlanView, StudentQuery, TranscriptCheck } from '~/types/gradua'

export interface StartDraft {
  institution: string
  course: string
  curriculum: string
  entry: string
  done: string[]
  activityHours: Record<string, number>
  track: string
  maxHours: string
  maxCourses: string
  reached: StartStep | ''
  origin: '' | 'course'
  id: string
}

export type StartStep = 'institution' | 'course' | 'curriculum' | 'entry' | 'completed' | 'preferences'
export type StartRoute = StartStep | 'result'

export const START_STEP_LABELS: Record<StartStep, string> = {
  institution: 'Universidade', course: 'Curso', curriculum: 'Estrutura', entry: 'Ingresso', completed: 'O que já cursou', preferences: 'Como quer cursar',
}
const STEPS: StartStep[] = ['institution', 'course', 'curriculum', 'entry', 'completed', 'preferences']
const EMPTY: StartDraft = { institution: '', course: '', curriculum: '', entry: '', done: [], activityHours: {}, track: '', maxHours: '384', maxCourses: '', reached: '', origin: '', id: '' }
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

interface SavedPlan { id: string, course: string, curriculum: string, created: boolean }
interface AccountPlan {
  id: string, institutionSlug: string, course: string, curriculum: string, entry: string, done: string[]
  activityHours: Record<string, number>, track: string | null, maxHours: number | null, maxCourses: number | null
}

function draftFrom(saved: AccountPlan): StartDraft {
  return {
    ...EMPTY, id: saved.id, institution: saved.institutionSlug, course: saved.course, curriculum: saved.curriculum,
    entry: saved.entry, done: saved.done, activityHours: saved.activityHours, track: saved.track ?? '',
    maxHours: saved.maxHours ? String(saved.maxHours) : EMPTY.maxHours, maxCourses: saved.maxCourses ? String(saved.maxCourses) : '', reached: 'preferences',
  }
}

export function studentQuery(draft: StartDraft): StudentQuery {
  const query: StudentQuery = { done: draft.done }
  for (const [code, hours] of Object.entries(draft.activityHours)) if (hours > 0) query[`h.${code}`] = String(hours)
  return query
}

export function useStartWizard() {
  const { fetchInstitutions, fetchInstitution } = useInstitutions()
  const { fetchCurriculum, fetchCheck, fetchPlan } = useCurricula()
  const { me } = useAuth()
  const api = useApi()
  const route = useRoute()
  const router = useRouter()

  // Rascunho só desta aba e só desta criação (o id na URL); uma criação nova apaga o rascunho anterior.
  const draft = useSessionStorage<StartDraft>('gradua.start.draft', { ...EMPTY }, { mergeDefaults: true })
  const planStore = usePlanStore()
  const at = (step: StartRoute) => `/app/start/${draft.value.id}/${step}`
  const requested = computed<StartRoute | ''>(() => {
    const step = route.params.step
    return typeof step === 'string' && [...STEPS, 'result'].includes(step) ? step as StartRoute : ''
  })
  const current = ref<StartStep>('institution')
  const direction = ref<'forward' | 'back'>('forward')
  const phase = ref<'steps' | 'generating' | 'ready'>('steps')
  const plan = ref<PlanView | null>(null)
  const failed = ref(false)

  const { data: institutions, status: institutionsStatus } = useAsyncData('start-institutions', fetchInstitutions, { default: () => [] as InstitutionSummary[] })
  const { data: detail, status: detailStatus } = useAsyncData(
    'start-institution',
    () => draft.value.institution ? fetchInstitution(draft.value.institution).catch(() => null) : Promise.resolve(null),
    { watch: [() => draft.value.institution], server: false, default: () => null as InstitutionDetail | null },
  )
  const { data: curriculum, status: curriculumStatus } = useAsyncData(
    'start-curriculum',
    () => draft.value.course ? fetchCurriculum(draft.value.course, draft.value.curriculum || undefined).catch(() => null) : Promise.resolve(null),
    { watch: [() => draft.value.course, () => draft.value.curriculum], server: false, default: () => null as CurriculumDetail | null },
  )

  const student = computed(() => studentQuery(draft.value))
  const studentKey = refDebounced(computed(() => JSON.stringify(student.value)), 400)
  const { data: check } = useAsyncData(
    'start-check',
    () => current.value === 'completed' && draft.value.course
      ? fetchCheck(draft.value.course, draft.value.curriculum, student.value).catch(() => null)
      : Promise.resolve(null),
    { watch: [studentKey, current], server: false, default: () => null as TranscriptCheck | null },
  )

  const institution = computed(() => institutions.value.find(i => i.slug === draft.value.institution))
  const course = computed<CourseCard | undefined>(() => detail.value?.campuses.flatMap(c => c.courses).find(c => c.slug === draft.value.course))
  const steps = computed(() => STEPS.filter(step => step === current.value || (
    !(draft.value.origin === 'course' && (step === 'institution' || step === 'course'))
    && !(step === 'curriculum' && course.value && course.value.curricula.length <= 1))))
  const index = computed(() => Math.max(0, steps.value.indexOf(current.value)))
  const semester = computed(() => draft.value.entry ? semesterNumber(draft.value.entry) : 0)

  const answered: Record<StartStep, () => boolean> = {
    institution: () => !!institution.value,
    course: () => !!course.value,
    curriculum: () => !!draft.value.curriculum,
    entry: () => !!draft.value.entry,
    completed: () => true,
    preferences: () => !!draft.value.maxHours,
  }
  const canContinue = computed(() => answered[current.value]())

  const filled: Record<StartStep, () => boolean> = {
    institution: () => !!draft.value.institution,
    course: () => !!draft.value.course,
    curriculum: () => !!draft.value.curriculum,
    entry: () => !!draft.value.entry,
    completed: () => true,
    preferences: () => !!draft.value.maxHours,
  }
  const reachedIndex = computed(() => {
    if (draft.value.reached) return STEPS.indexOf(draft.value.reached)
    const missing = STEPS.findIndex(step => step !== 'completed' && !filled[step]())
    return missing === -1 ? STEPS.indexOf('completed') : missing
  })

  // Primeiro passo que ainda falta: não dá para pular para frente pela URL.
  function allowedStep(wanted: StartRoute): StartRoute {
    const target = wanted === 'result' ? STEPS.length : STEPS.indexOf(wanted)
    for (const [i, step] of STEPS.entries()) {
      if (i >= target) break
      if (!filled[step]() || (i > reachedIndex.value && steps.value.includes(step))) return step
    }
    return wanted
  }

  const trail = computed(() => {
    const items: { step: StartStep, label: string }[] = []
    if (institution.value) items.push({ step: 'institution', label: institution.value.acronym })
    if (course.value) items.push({ step: 'course', label: course.value.name })
    if (draft.value.curriculum) items.push({ step: 'curriculum', label: `Estrutura ${draft.value.curriculum}` })
    if (draft.value.entry) items.push({ step: 'entry', label: `Ingresso ${draft.value.entry} (${semester.value}º semestre)` })
    items.push({ step: 'completed', label: `${draft.value.done.length} ${draft.value.done.length === 1 ? 'cadeira feita' : 'cadeiras feitas'}` })
    return items.filter(t => STEPS.indexOf(t.step) < STEPS.indexOf(current.value) || phase.value !== 'steps')
  })

  function go(step: StartRoute) {
    if (step === 'institution' || step === 'course') draft.value.origin = ''
    return router.push(at(step))
  }

  function show(step: StartRoute) {
    const from = phase.value === 'steps' ? STEPS.indexOf(current.value) : STEPS.length
    const to = step === 'result' ? STEPS.length : STEPS.indexOf(step)
    direction.value = to >= from ? 'forward' : 'back'
    if (to > STEPS.indexOf(draft.value.reached || 'institution')) draft.value.reached = step === 'result' ? 'preferences' : step
    if (step === 'result') {
      if (plan.value) phase.value = 'ready'
      else generate()
    }
    else {
      current.value = step
      phase.value = 'steps'
    }
    window.scrollTo({ top: 0 })
  }

  watch(requested, (wanted) => {
    const target = allowedStep(wanted || draft.value.reached || 'institution')
    if (target !== wanted) return router.replace(at(target))
    show(target)
  })
  watch(() => JSON.stringify({ ...draft.value, reached: '', origin: '', id: '' }), () => { plan.value = null })

  function selectInstitution(slug: string) {
    if (draft.value.institution !== slug) Object.assign(draft.value, { ...EMPTY, id: draft.value.id, entry: draft.value.entry, institution: slug })
  }

  function selectCourse(card: CourseCard) {
    if (draft.value.course !== card.slug) Object.assign(draft.value, { course: card.slug, curriculum: card.current.code, done: [], activityHours: {}, track: '' })
  }

  function selectCurriculum(code: string) {
    if (draft.value.curriculum !== code) Object.assign(draft.value, { curriculum: code, done: [], activityHours: {}, track: '' })
  }

  function back() {
    const previous = steps.value[index.value - 1]
    if (previous) go(previous)
  }

  function next() {
    if (!canContinue.value) return
    go(steps.value[index.value + 1] ?? 'result')
  }


  async function generate() {
    phase.value = 'generating'
    failed.value = false
    const minimum = new Promise(resolve => setTimeout(resolve, 1400))
    try {
      const options = { track: draft.value.track || undefined, hours: draft.value.maxHours, courses: draft.value.maxCourses || undefined }
      const [result] = await Promise.all([fetchPlan(draft.value.course, draft.value.curriculum, student.value, options), minimum])
      plan.value = result
      phase.value = 'ready'
      window.scrollTo({ top: 0 })
    }
    catch {
      failed.value = true
      router.replace(at('preferences'))
    }
  }

  onMounted(async () => {
    const urlId = route.params.id
    // Sem id na URL (ou um endereço antigo): é uma criação nova.
    if (typeof urlId !== 'string' || !UUID.test(urlId)) {
      const id = crypto.randomUUID()
      // Vindo de "Planejar este curso": universidade, curso e estrutura já escolhidos.
      const { institution: i, course: c, curriculum: cu } = route.query
      if (typeof i === 'string' && typeof c === 'string') {
        const code = typeof cu === 'string' ? cu : ''
        const step = code ? 'entry' : 'curriculum'
        draft.value = { ...EMPTY, id, institution: i, course: c, curriculum: code, origin: 'course', reached: step }
        return router.replace(at(step))
      }
      draft.value = { ...EMPTY, id }
      return router.replace(at('institution'))
    }
    if (draft.value.id !== urlId) {
      // "Ajustar respostas": o id é de um plano salvo, e o rascunho vem da conta.
      const saved = me.value ? await api<AccountPlan>(`/api/v1/me/plans/${urlId}`).catch(() => null) : null
      draft.value = saved ? draftFrom(saved) : { ...EMPTY, id: urlId }
      if (saved && !requested.value) return router.replace(at('completed'))
    }
    const wanted = requested.value || draft.value.reached || 'institution'
    const target = allowedStep(wanted)
    if (target !== requested.value) return router.replace(at(target))
    show(target)
  })

  const wantsToSave = ref(false)
  const saving = ref(false)
  const saveError = ref('')
  const conflict = ref('')

  function saveBody() {
    const d = draft.value
    return {
      course: d.course, curriculum: d.curriculum, entry: d.entry, done: d.done, activityHours: d.activityHours,
      track: d.track || null, maxHours: Number(d.maxHours) || null, maxCourses: Number(d.maxCourses) || null,
    }
  }

  async function save(replace = false) {
    if (!me.value) {
      wantsToSave.value = true
      return router.replace({ query: { ...route.query, auth: 'signup', intent: 'save' } })
    }
    saving.value = true
    saveError.value = ''
    try {
      const saved = await api<SavedPlan>(`/api/v1/me/plans/${draft.value.id}`, {
        method: 'PUT', query: replace ? { replace: true } : undefined, body: saveBody(),
      })
      planStore.draft = { ...draft.value, id: saved.id }
      planStore.currentId = saved.id
      conflict.value = ''
      return navigateTo('/app')
    }
    catch (e) {
      const data = (e as { data?: { code?: string, detail?: string } }).data
      if (data?.code === 'plan.curriculum-exists') conflict.value = data.detail ?? ''
      else saveError.value = errorMessage(e)
    }
    finally {
      saving.value = false
    }
  }
  watch([me, () => route.query.auth], ([user, auth]) => {
    if (user && wantsToSave.value && !auth) {
      wantsToSave.value = false
      save()
    }
  })

  const loading = computed(() => ({
    institutions: institutionsStatus.value === 'pending',
    courses: detailStatus.value === 'pending',
    curriculum: curriculumStatus.value === 'pending',
  }))

  return {
    draft, current, steps, index, direction, phase, plan, failed, institutions, detail, curriculum, check, institution, course,
    semester, loading, canContinue, trail, go, back, next, save, saving, saveError, conflict, selectInstitution, selectCourse, selectCurriculum,
  }
}

export function useInstitutionChoices(institutions: Ref<InstitutionSummary[]>) {
  const query = ref('')
  const category = ref('all')
  const uf = ref('all')
  const limit = ref(12)

  const categories = computed(() => [...new Map(institutions.value.map(i => [i.category, i.categoryPlural])).entries()]
    .map(([value, label]) => ({ value, label })))
  const states = computed(() => [...new Set(institutions.value.map(i => i.state))].sort())
  const filtering = computed(() => !!query.value.trim() || category.value !== 'all' || uf.value !== 'all')
  const matches = computed(() => {
    const q = plain(query.value.trim())
    const list = institutions.value.filter(i =>
      (!q || plain(`${i.acronym} ${i.name} ${i.city}`).includes(q))
      && (category.value === 'all' || i.category === category.value)
      && (uf.value === 'all' || i.state === uf.value))
    return filtering.value ? list : [...list].sort((a, b) => b.courseCount - a.courseCount).slice(0, 6)
  })
  const shown = computed(() => matches.value.slice(0, limit.value))
  watch([query, category, uf], () => { limit.value = 12 })

  return { query, category, uf, categories, states, filtering, matches, shown, more: () => { limit.value += 12 } }
}

export function useCourseChoices(detail: Ref<InstitutionDetail | null>) {
  const query = ref('')
  const campus = ref('all')
  const degree = ref('all')
  const shift = ref('all')
  const campusName = (name: string) => name.replace(/^Campus d[aeo]s? /, '')

  const all = computed(() => (detail.value?.campuses ?? []).flatMap(c => c.courses.map(course => ({ ...course, shortName: course.name.replace(/\s*\([^)]*\)$/, ''), campusSlug: c.slug, campus: campusName(c.name) }))))
  const options = computed(() => ({
    campuses: (detail.value?.campuses ?? []).map(c => ({ value: c.slug, label: campusName(c.name) })),
    degrees: [...new Map(all.value.map(c => [c.degree, c.degreeLabel])).entries()].map(([value, label]) => ({ value, label })),
    shifts: [...new Map(all.value.map(c => [c.shift, c.shiftLabel])).entries()].map(([value, label]) => ({ value, label })),
  }))
  const beforeCampus = computed(() => {
    const q = plain(query.value.trim())
    return all.value.filter(c =>
      (!q || plain(c.name).includes(q))
      && (degree.value === 'all' || c.degree === degree.value)
      && (shift.value === 'all' || c.shift === shift.value))
  })
  const campusCounts = computed(() => {
    const counts: Record<string, number> = { all: beforeCampus.value.length }
    for (const c of beforeCampus.value) counts[c.campusSlug] = (counts[c.campusSlug] ?? 0) + 1
    return counts
  })
  const groups = computed(() => {
    const list = beforeCampus.value.filter(c => campus.value === 'all' || c.campusSlug === campus.value)
    const byCampus = new Map<string, typeof list>()
    for (const c of list) byCampus.set(c.campus, [...(byCampus.get(c.campus) ?? []), c])
    return [...byCampus.entries()].map(([name, courses]) => ({ name, courses }))
  })
  const total = computed(() => groups.value.reduce((n, g) => n + g.courses.length, 0))

  return { query, campus, degree, shift, options, campusCounts, groups, total }
}

export function useEntryTerm(draft: Ref<StartDraft>) {
  const now = currentTerm()
  const terms = recentTerms(14).map(term => ({ term, semester: semesterNumber(term) }))
  const semester = computed(() => draft.value.entry ? semesterNumber(draft.value.entry) : 0)
  return { terms, semester, now }
}

export function useCompletedPicker(draft: Ref<StartDraft>, curriculum: Ref<CurriculumDetail | null>, semester: Ref<number>) {
  const items = computed(() => curriculum.value?.components ?? [])
  const names = computed(() => new Map(items.value.map(i => [i.code, i.name])))
  const doneSet = computed(() => new Set(draft.value.done))

  const terms = computed(() => {
    const byTerm = new Map<number, CurriculumItem[]>()
    for (const item of items.value) {
      if (!item.mandatory || item.activity || !item.suggestedTerm) continue
      byTerm.set(item.suggestedTerm, [...(byTerm.get(item.suggestedTerm) ?? []), item])
    }
    return [...byTerm.entries()].sort((a, b) => a[0] - b[0]).map(([number, list]) => ({
      key: String(number),
      number,
      name: `${number}º semestre`,
      items: list,
      count: list.length,
      hours: list.reduce((n, i) => n + i.hours, 0),
      marked: list.filter(i => doneSet.value.has(i.code)).length,
    }))
  })

  const electiveQuery = ref('')
  const electives = computed(() => items.value.filter(i => !i.mandatory && !i.activity))
  const shownElectives = computed(() => {
    const q = plain(electiveQuery.value.trim())
    return electives.value.filter(i => !q || plain(`${i.name} ${i.code}`).includes(q))
  })
  const activities = computed(() => items.value.filter(i => i.activity))

  const counts = computed(() => ({
    mandatory: terms.value.reduce((n, t) => n + t.marked, 0),
    electives: electives.value.filter(i => doneSet.value.has(i.code)).length,
    activities: activities.value.filter(i => (draft.value.activityHours[i.code] ?? 0) > 0).length,
  }))

  function requires(item: CurriculumItem) {
    const official = item.prerequisites.map(c => names.value.get(c) ?? c)
    if (official.length) return `Exige: ${official.join(', ')}`
    const suggested = item.suggestedPrerequisites.map(c => names.value.get(c) ?? c)
    return suggested.length ? `Sugerido (não oficial): ${suggested.join(', ')}` : ''
  }

  function toggle(code: string) {
    draft.value.done = doneSet.value.has(code) ? draft.value.done.filter(c => c !== code) : [...draft.value.done, code]
  }

  function markTerm(number: number) {
    const term = terms.value.find(t => t.number === number)
    if (!term) return
    const codes = term.items.map(i => i.code)
    draft.value.done = term.marked === term.count
      ? draft.value.done.filter(c => !codes.includes(c))
      : [...new Set([...draft.value.done, ...codes])]
  }

  function markUntil(term: number) {
    const mandatory = new Set(terms.value.flatMap(t => t.items.map(i => i.code)))
    const before = terms.value.filter(t => t.number < term).flatMap(t => t.items.map(i => i.code))
    draft.value.done = [...draft.value.done.filter(c => !mandatory.has(c)), ...before]
  }

  function setActivityHours(code: string, value: string) {
    const hours = Math.max(0, Math.min(9999, Number.parseInt(value, 10) || 0))
    draft.value.activityHours = { ...draft.value.activityHours, [code]: hours }
  }

  const shortcut = computed(() => Math.max(1, Math.min(semester.value, (terms.value.at(-1)?.number ?? 1) + 1)))

  return { terms, electiveQuery, electives, shownElectives, activities, counts, doneSet, requires, toggle, markTerm, markUntil, setActivityHours, shortcut }
}

const WEEKS_PER_TERM = 16
const TYPICAL_COURSE_HOURS = 64

export function usePlanPreferences(draft: Ref<StartDraft>, curriculum: Ref<CurriculumDetail | null>) {
  const tracks = computed(() => curriculum.value?.tracks ?? [])
  const hourOptions = [256, 320, 384, 448, 512].map(h => ({ value: String(h), hours: h, weekly: Math.round(h / WEEKS_PER_TERM) }))
  const maxFitting = computed(() => Math.floor(Number(draft.value.maxHours) / TYPICAL_COURSE_HOURS))
  const courseOptions = computed(() => [3, 4, 5, 6, 7, 8]
    .map(n => ({ value: String(n), count: n, weekly: Math.round((n * TYPICAL_COURSE_HOURS) / WEEKS_PER_TERM), fits: n <= maxFitting.value })))
  watch(maxFitting, (max) => {
    if (draft.value.maxCourses && Number(draft.value.maxCourses) > max) draft.value.maxCourses = ''
  })
  return { tracks, hourOptions, courseOptions, maxFitting, weeks: WEEKS_PER_TERM, typical: TYPICAL_COURSE_HOURS }
}

export function usePlanResult(plan: Ref<PlanView | null>) {
  const percentDone = computed(() => {
    const total = plan.value?.progress.total
    return total ? percent(total.doneHours, total.requiredHours) : 0
  })
  const graduation = computed(() => plan.value?.terms.at(-1)?.label ?? currentTerm())
  const remaining = computed(() => plan.value?.terms.length ?? 0)
  const terms = computed(() => (plan.value?.terms ?? []).map(t => ({ ...t, key: t.label, name: t.label, count: t.components.length })))
  return { percentDone, graduation, remaining, terms }
}
