import { StorageSerializers, useLocalStorage } from '@vueuse/core'
import { defineStore } from 'pinia'
import type { CurriculumDetail, PlanDetail, PlanSummary, ScenarioSummary } from '~/types/gradua'
import type { StartDraft } from '~/composables/useStartWizard'

export const usePlanStore = defineStore('plan', () => {
  const api = useApi()
  const drafts = useDrafts()
  const { fetchCurriculum } = useCurricula()

  // Plano que ficou no navegador antes da A3; oferecido uma vez para ir para a conta.
  if (import.meta.client && !localStorage.getItem('gradua.plan') && localStorage.getItem('gradua.start')) {
    localStorage.setItem('gradua.plan', localStorage.getItem('gradua.start')!)
    localStorage.removeItem('gradua.start')
  }
  const browserPlan = useLocalStorage<StartDraft | null>('gradua.plan', null, { serializer: StorageSerializers.object })
  // Só para o /app sem id saber qual curso abrir; o curso aberto é o da URL.
  const lastOpened = useLocalStorage<string>('gradua.current-plan', '')

  const plans = ref<PlanSummary[]>([])
  const detail = ref<PlanDetail | null>(null)
  // E se? (C1): os cenários do curso aberto e, num cenário, o plano principal para comparar.
  const scenarios = ref<ScenarioSummary[]>([])
  const main = ref<PlanDetail | null>(null)
  const isScenario = computed(() => detail.value?.kind === 'scenario')
  const curriculum = ref<CurriculumDetail | null>(null)
  const status = ref<'idle' | 'loading' | 'ready' | 'missing' | 'error'>('idle')
  const plan = computed(() => detail.value?.plan ?? null)
  const hasBrowserPlan = computed(() => !!browserPlan.value?.course && !!browserPlan.value.entry)

  // Outra conta (ou saiu): nada do plano anterior fica na tela.
  const { me } = useAuth()
  watch(() => me.value?.id, (now, before) => {
    if (before === undefined || now === before) return
    plans.value = []
    detail.value = null
    curriculum.value = null
    status.value = 'idle'
    if (!now) lastOpened.value = ''
  })

  async function loadList() {
    plans.value = await api<PlanSummary[]>('/api/v1/me/plans')
    return plans.value
  }

  // Para onde o /app sem id leva: o último curso aberto, ou o mais recente.
  async function entry(): Promise<string | null> {
    const list = await loadList()
    if (!list.length) return null
    return list.some(p => p.id === lastOpened.value) ? lastOpened.value : list[0]!.id
  }

  async function open(id: string) {
    if (detail.value?.id !== id) status.value = 'loading'
    try {
      const [loaded, list] = await Promise.all([
        api<PlanDetail>(`/api/v1/me/plans/${id}`), api<ScenarioSummary[]>(`/api/v1/me/plans/${id}/scenarios`), loadList()])
      const [course, mainPlan] = await Promise.all([
        fetchCurriculum(loaded.course, loaded.curriculum).catch(() => null),
        loaded.kind === 'scenario' ? api<PlanDetail>(`/api/v1/me/plans/${loaded.mainId}`) : Promise.resolve(null),
      ])
      curriculum.value = course
      scenarios.value = list
      main.value = mainPlan
      detail.value = loaded
      if (loaded.kind === 'main') lastOpened.value = loaded.id
      status.value = 'ready'
    }
    catch (e) {
      const code = (e as { statusCode?: number }).statusCode
      status.value = code === 404 || code === 400 ? 'missing' : 'error'
    }
  }

  async function importBrowserPlan() {
    const d = browserPlan.value
    if (!d) return null
    const saved = await drafts.save(await drafts.createWith(d))
    browserPlan.value = null
    return saved.id
  }

  function dismissBrowserPlan() {
    browserPlan.value = null
  }

  async function savePreferences(prefs: { track: string | null, maxHours: number, maxCourses: number | null }) {
    if (!detail.value) return
    detail.value = await api<PlanDetail>(`/api/v1/me/plans/${detail.value.id}`, { method: 'PATCH', body: prefs })
    await loadList().catch(() => {})
  }

  async function adjust(code: string, body: { kind: string, term: string | null }) {
    if (!detail.value) return
    detail.value = await api<PlanDetail>(`/api/v1/me/plans/${detail.value.id}/adjustments/${code}`, { method: 'PUT', body })
    await loadList().catch(() => {})
  }

  async function undo(code: string) {
    if (!detail.value) return
    detail.value = await api<PlanDetail>(`/api/v1/me/plans/${detail.value.id}/adjustments/${code}`, { method: 'DELETE' })
    await loadList().catch(() => {})
  }

  async function refreshScenarios() {
    if (detail.value) scenarios.value = await api<ScenarioSummary[]>(`/api/v1/me/plans/${detail.value.id}/scenarios`)
  }

  // Cria a partir do plano aberto e devolve o id, para a tela ir até ele.
  async function createScenario(name?: string) {
    if (!detail.value) return null
    const created = await api<PlanDetail>(`/api/v1/me/plans/${detail.value.id}/scenarios`, { method: 'POST', body: name ? { name } : {} })
    return created.id
  }

  async function renameScenario(name: string) {
    if (!detail.value) return
    detail.value = await api<PlanDetail>(`/api/v1/me/plans/${detail.value.id}`, { method: 'PATCH', body: { name } })
    await refreshScenarios()
  }

  // Descarta o cenário aberto e devolve o id do principal, para onde a tela volta.
  async function discardScenario() {
    if (!detail.value) return null
    const mainId = detail.value.mainId
    await api(`/api/v1/me/plans/${detail.value.id}`, { method: 'DELETE' })
    return mainId
  }

  async function adoptScenario() {
    if (!detail.value) return null
    const adopted = await api<PlanDetail>(`/api/v1/me/plans/${detail.value.id}/adopt`, { method: 'POST' })
    lastOpened.value = adopted.id
    await loadList().catch(() => {})
    return adopted.id
  }

  async function closeCurrent() {
    if (!detail.value) return
    await api(`/api/v1/me/plans/${detail.value.id}/close`, { method: 'POST' })
    lastOpened.value = ''
    detail.value = null
  }

  // Depois de salvar no /app/new: o próximo /app abre o plano salvo, já da conta.
  function opened(id: string) {
    lastOpened.value = id
    detail.value = null
    status.value = 'idle'
  }

  return {
    plans, detail, curriculum, plan, status, hasBrowserPlan, scenarios, main, isScenario,
    createScenario, renameScenario, discardScenario, adoptScenario,
    entry, open, importBrowserPlan, dismissBrowserPlan, savePreferences, adjust, undo, closeCurrent, opened,
  }
})
