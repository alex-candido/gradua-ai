import { StorageSerializers, useLocalStorage } from '@vueuse/core'
import { defineStore } from 'pinia'
import type { CurriculumDetail, PlanView } from '~/types/gradua'
import type { StartDraft } from '~/composables/useStartWizard'

export const usePlanStore = defineStore('plan', () => {
  const { fetchCurriculum, fetchPlan } = useCurricula()
  // O plano salvo (até a parte A3 guardar no banco); o rascunho do /app/start fica à parte, na sessão.
  if (import.meta.client && !localStorage.getItem('gradua.plan') && localStorage.getItem('gradua.start')) {
    localStorage.setItem('gradua.plan', localStorage.getItem('gradua.start')!)
    localStorage.removeItem('gradua.start')
  }
  const draft = useLocalStorage<StartDraft | null>('gradua.plan', null, { serializer: StorageSerializers.object })
  // O último plano aberto na conta; o /app passa a ler da conta na T08 da A3.
  const currentId = useLocalStorage<string>('gradua.current-plan', '')
  const plan = ref<PlanView | null>(null)
  const curriculum = ref<CurriculumDetail | null>(null)
  const status = ref<'idle' | 'loading' | 'ready' | 'error'>('idle')

  const hasPlan = computed(() => !!draft.value?.course && !!draft.value.entry)

  async function load() {
    const d = draft.value
    if (!d?.course) return
    status.value = 'loading'
    try {
      const options = { track: d.track || undefined, hours: d.maxHours, courses: d.maxCourses || undefined }
      const [detail, view] = await Promise.all([
        fetchCurriculum(d.course, d.curriculum || undefined),
        fetchPlan(d.course, d.curriculum, studentQuery(d), options),
      ])
      curriculum.value = detail
      plan.value = view
      status.value = 'ready'
    }
    catch {
      status.value = 'error'
    }
  }

  return { draft, currentId, plan, curriculum, status, hasPlan, load }
})
