import { refDebounced } from '@vueuse/core'
import { storeToRefs } from 'pinia'
import type { TranscriptCheck } from '~/types/gradua'
import type { StartDraft } from '~/composables/useStartWizard'

// Folha "Seu histórico": a mesma lista do passo "O que já cursou", gravada no plano aberto.
export function useHistorySheet(open: Ref<boolean>) {
  const store = usePlanStore()
  const { detail, curriculum } = storeToRefs(store)
  const { fetchCheck } = useCurricula()
  const api = useApi()
  const draft = ref<StartDraft>(blank())
  const saving = ref(false)
  const failed = ref(false)

  function blank(): StartDraft {
    const d = detail.value
    return {
      institution: d?.institutionSlug ?? '', course: d?.course ?? '', curriculum: d?.curriculum ?? '', entry: d?.entry ?? '',
      done: [...(d?.done ?? [])], activityHours: { ...(d?.activityHours ?? {}) }, track: d?.track ?? '',
      maxHours: String(d?.maxHours ?? 384), maxCourses: d?.maxCourses ? String(d.maxCourses) : '', reached: '', origin: '', id: d?.id ?? '',
    }
  }
  // Abre sempre com o que está salvo; fechar sem salvar descarta.
  watch(open, (isOpen) => {
    if (!isOpen) return
    draft.value = blank()
    failed.value = false
  })

  const semester = computed(() => detail.value?.entry ? semesterNumber(detail.value.entry) : 0)
  const key = refDebounced(computed(() => JSON.stringify(studentQuery(draft.value))), 400)
  const check = ref<TranscriptCheck | null>(null)
  watch([key, open], async () => {
    if (!open.value || !draft.value.course) return
    check.value = await fetchCheck(draft.value.course, draft.value.curriculum, studentQuery(draft.value)).catch(() => null)
  })

  const changed = computed(() => !!detail.value && (
    JSON.stringify([...draft.value.done].sort()) !== JSON.stringify([...detail.value.done].sort())
    || JSON.stringify(draft.value.activityHours) !== JSON.stringify(detail.value.activityHours)))

  async function save() {
    const d = detail.value
    if (!d) return
    saving.value = true
    failed.value = false
    try {
      await api(`/api/v1/me/plans/${d.id}/history`, {
        method: 'PUT',
        body: { done: draft.value.done, activityHours: draft.value.activityHours },
      })
      await store.open(d.id)
      open.value = false
    }
    catch {
      failed.value = true
    }
    finally {
      saving.value = false
    }
  }

  return { draft, curriculum, check, semester, changed, saving, failed, save }
}
