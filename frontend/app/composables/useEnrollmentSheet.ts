import { storeToRefs } from 'pinia'
import type { EnrollmentCourse } from '~/components/domain/EnrollmentList.vue'

// Folha "Matrícula de …" (B1): as cadeiras que o plano pôs no semestre, já marcadas.
export function useEnrollmentSheet(open: Ref<boolean>) {
  const store = usePlanStore()
  const { detail, curriculum } = storeToRefs(store)
  const api = useApi()
  const selected = ref<string[]>([])
  const saving = ref<'confirm' | 'skip' | null>(null)
  const failed = ref(false)

  const term = computed(() => detail.value?.cycle.pendingTerm ?? detail.value?.cycle.current.term ?? '')
  const items = computed(() => new Map((curriculum.value?.components ?? []).map(c => [c.code, c])))
  const planned = computed(() => detail.value?.plan.terms.find(t => t.label === term.value))
  const enrolled = computed(() => detail.value?.cycle.terms.find(t => t.term === term.value && t.status === 'in_progress'))

  const courses = computed<EnrollmentCourse[]>(() => enrolled.value
    ? enrolled.value.components.map(c => ({ code: c.code, name: c.name, hours: c.hours ?? items.value.get(c.code)?.hours ?? 0 }))
    : (planned.value?.components ?? []).map(c => ({ code: c.code, name: c.name, hours: c.workloadHours })))
  const available = computed<EnrollmentCourse[]>(() => {
    const done = new Set(detail.value?.done ?? [])
    const codes = planned.value?.addable.length
      ? planned.value.addable
      : [...items.value.values()].filter(c => c.scheduledInTerms && !c.activity && !done.has(c.code)).map(c => c.code)
    return codes.flatMap((code) => {
      const item = items.value.get(code)
      return item ? [{ code, name: item.name, hours: item.hours }] : []
    }).sort((a, b) => a.name.localeCompare(b.name, 'pt-BR'))
  })

  // Abre sempre com o que o plano sugere (ou com a matrícula já feita); fechar sem salvar descarta.
  watch(open, (isOpen) => {
    if (!isOpen) return
    selected.value = courses.value.map(c => c.code)
    failed.value = false
  })

  async function send(body: { codes: string[] } | { skip: true }, kind: 'confirm' | 'skip') {
    const d = detail.value
    if (!d || !term.value) return
    saving.value = kind
    failed.value = false
    try {
      await api(`/api/v1/me/plans/${d.id}/terms/${term.value}/enrollment`, { method: 'PUT', body })
      await store.open(d.id)
      open.value = false
    }
    catch {
      failed.value = true
    }
    finally {
      saving.value = null
    }
  }

  const confirm = () => send({ codes: selected.value }, 'confirm')
  const skip = () => send({ skip: true }, 'skip')

  return { term, courses, available, selected, saving, failed, confirm, skip }
}
