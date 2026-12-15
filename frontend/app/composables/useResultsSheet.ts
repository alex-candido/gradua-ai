import { storeToRefs } from 'pinia'
import type { ResultCourse, TermResult } from '~/components/domain/ResultList.vue'
import type { TermResultsResponse } from '~/types/gradua'

// Folha "Como foi …?" (B1): o resultado de cada cadeira do semestre e a formatura antes e depois.
export function useResultsSheet(open: Ref<boolean>, term: Ref<string>) {
  const store = usePlanStore()
  const { detail, curriculum } = storeToRefs(store)
  const api = useApi()
  const results = ref<Record<string, TermResult | undefined>>({})
  const hours = ref<Record<string, number | undefined>>({})
  const saving = ref(false)
  const failed = ref(false)
  const outcome = ref<{ before: string | null, after: string | null } | null>(null)

  const cycleTerm = computed(() => detail.value?.cycle.terms.find(t => t.term === term.value))
  const items = computed(() => new Map((curriculum.value?.components ?? []).map(c => [c.code, c] as const)))
  const courses = computed<ResultCourse[]>(() => (cycleTerm.value?.components ?? []).map(c => ({
    code: c.code, name: c.name, hours: items.value.get(c.code)?.hours ?? c.hours ?? 0, activity: !!items.value.get(c.code)?.activity,
  })))
  // Guardado ao abrir: salvar conclui o semestre, e o título não deve trocar na frente da aluna.
  const correcting = ref(false)
  const complete = computed(() => courses.value.length > 0 && courses.value.every(c => results.value[c.code]))

  // Abre com os resultados já dados (para corrigir) ou em branco.
  watch(open, (isOpen) => {
    if (!isOpen) return
    const given = cycleTerm.value?.components ?? []
    results.value = Object.fromEntries(given.filter(c => c.result).map(c => [c.code, c.result as TermResult]))
    hours.value = Object.fromEntries(given.filter(c => c.hours && items.value.get(c.code)?.activity).map(c => [c.code, c.hours as number]))
    correcting.value = cycleTerm.value?.status === 'completed'
    failed.value = false
    outcome.value = null
  })

  async function save() {
    const d = detail.value
    if (!d || !complete.value) return
    saving.value = true
    failed.value = false
    try {
      const activityHours = Object.fromEntries(Object.entries(hours.value).filter(([code, h]) => h && results.value[code] === 'passed'))
      const response = await api<TermResultsResponse>(`/api/v1/me/plans/${d.id}/terms/${term.value}/results`, {
        method: 'PUT', body: { results: results.value, activityHours },
      })
      outcome.value = { before: response.graduationBefore, after: response.graduationAfter }
      await store.open(d.id)
    }
    catch {
      failed.value = true
    }
    finally {
      saving.value = false
    }
  }

  return { courses, results, hours, correcting, complete, saving, failed, outcome, save }
}
