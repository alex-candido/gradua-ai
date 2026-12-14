import { StorageSerializers, useLocalStorage } from '@vueuse/core'
import { defineStore } from 'pinia'
import type { CurriculumDetail, PlanDetail, PlanSummary } from '~/types/gradua'
import type { StartDraft } from '~/composables/useStartWizard'

export const usePlanStore = defineStore('plan', () => {
  const api = useApi()
  const { fetchCurriculum } = useCurricula()

  // Plano que ficou no navegador antes da A3; oferecido uma vez para ir para a conta.
  if (import.meta.client && !localStorage.getItem('gradua.plan') && localStorage.getItem('gradua.start')) {
    localStorage.setItem('gradua.plan', localStorage.getItem('gradua.start')!)
    localStorage.removeItem('gradua.start')
  }
  const browserPlan = useLocalStorage<StartDraft | null>('gradua.plan', null, { serializer: StorageSerializers.object })
  const currentId = useLocalStorage<string>('gradua.current-plan', '')

  const plans = ref<PlanSummary[]>([])
  const detail = ref<PlanDetail | null>(null)
  const curriculum = ref<CurriculumDetail | null>(null)
  const status = ref<'idle' | 'loading' | 'ready' | 'empty' | 'error'>('idle')
  const plan = computed(() => detail.value?.plan ?? null)

  // Outra conta (ou saiu): nada do plano anterior fica na tela.
  const { me } = useAuth()
  watch(() => me.value?.id, (now, before) => {
    if (before === undefined || now === before) return
    plans.value = []
    detail.value = null
    curriculum.value = null
    status.value = 'idle'
    if (!now) currentId.value = ''
  })
  const offerBrowserPlan = computed(() => status.value === 'empty' && !!browserPlan.value?.course && !!browserPlan.value.entry)

  async function open(id: string) {
    const loaded = await api<PlanDetail>(`/api/v1/me/plans/${id}`)
    curriculum.value = await fetchCurriculum(loaded.course, loaded.curriculum).catch(() => null)
    detail.value = loaded
    currentId.value = loaded.id
  }

  // Recarrega sempre ao abrir o /app; o esqueleto só aparece quando ainda não há plano na tela.
  async function load() {
    if (!detail.value) status.value = 'loading'
    try {
      plans.value = await api<PlanSummary[]>('/api/v1/me/plans')
      if (!plans.value.length) {
        detail.value = null
        status.value = 'empty'
        return
      }
      const id = plans.value.some(p => p.id === currentId.value) ? currentId.value : plans.value[0]!.id
      await open(id)
      status.value = 'ready'
    }
    catch {
      status.value = 'error'
    }
  }

  async function switchTo(id: string) {
    if (id === detail.value?.id) return
    status.value = 'loading'
    try {
      await open(id)
      status.value = 'ready'
    }
    catch {
      status.value = 'error'
    }
  }

  async function importBrowserPlan() {
    const d = browserPlan.value
    if (!d) return
    const saved = await api<{ id: string }>(`/api/v1/me/plans/${crypto.randomUUID()}`, {
      method: 'PUT',
      body: {
        course: d.course, curriculum: d.curriculum, entry: d.entry, done: d.done, activityHours: d.activityHours,
        track: d.track || null, maxHours: Number(d.maxHours) || null, maxCourses: Number(d.maxCourses) || null,
      },
    })
    browserPlan.value = null
    currentId.value = saved.id
    await load()
  }

  function dismissBrowserPlan() {
    browserPlan.value = null
  }

  async function refreshList() {
    plans.value = await api<PlanSummary[]>('/api/v1/me/plans').catch(() => plans.value)
  }

  async function savePreferences(prefs: { track: string | null, maxHours: number, maxCourses: number | null }) {
    if (!detail.value) return
    detail.value = await api<PlanDetail>(`/api/v1/me/plans/${detail.value.id}`, { method: 'PATCH', body: prefs })
    await refreshList()
  }

  async function closeCurrent() {
    if (!detail.value) return
    await api(`/api/v1/me/plans/${detail.value.id}/close`, { method: 'POST' })
    currentId.value = ''
    detail.value = null
    await load()
  }

  // Depois de salvar no /app/start: o /app abre o plano salvo e recarrega da conta.
  function opened(id: string) {
    currentId.value = id
    status.value = 'idle'
  }

  return { plans, detail, curriculum, plan, status, currentId, offerBrowserPlan, load, switchTo, savePreferences, closeCurrent, importBrowserPlan, dismissBrowserPlan, opened }
})
