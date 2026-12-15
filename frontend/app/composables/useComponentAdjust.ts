import { storeToRefs } from 'pinia'
import type { AdjustmentKind, CurrentAdjustment } from '~/components/domain/AdjustmentForm.vue'

const EXTRA_TERMS = 3

// Folha da cadeira no /app: fixar, adiar, tirar do plano e desfazer, salvando na conta.
export function useComponentAdjust() {
  const store = usePlanStore()
  const { detail, curriculum, plan } = storeToRefs(store)
  const selected = ref<string | null>(null)
  const open = computed({ get: () => !!selected.value, set: (v) => { if (!v) selected.value = null } })
  const saving = ref(false)
  const error = ref('')
  watch(selected, () => { error.value = '' })

  const items = computed(() => curriculum.value?.components ?? [])
  const sheet = computed(() => componentSheet(items.value, selected.value))
  const adjustments = computed(() => new Map((detail.value?.adjustments ?? []).map(a => [a.code, a])))
  const plannedIn = computed(() => new Map((plan.value?.terms ?? []).flatMap(t => t.components.map(c => [c.code, t.label] as const))))

  // Semestres do plano, mais alguns depois do último, para adiar além da formatura prevista.
  const terms = computed(() => {
    const labels = (plan.value?.terms ?? []).map(t => t.label)
    const first = labels[0]
    if (!first) return []
    const count = labels.length + EXTRA_TERMS
    return Array.from({ length: count }, (_, i) => termFromIndex(termIndex(first) + i))
  })

  const done = computed(() => !!selected.value && (
    !!detail.value?.done.includes(selected.value) || selected.value in (detail.value?.activityHours ?? {})))
  const current = computed<CurrentAdjustment | null>(() => {
    const a = selected.value ? adjustments.value.get(selected.value) : undefined
    return a ? { kind: a.kind as AdjustmentKind, term: a.term, expired: a.expired } : null
  })
  const planned = computed(() => (selected.value && plannedIn.value.get(selected.value)) || null)
  const canDrop = computed(() => {
    const item = items.value.find(i => i.code === selected.value)
    return !!item && !item.mandatory && !item.activity
  })

  const dropped = computed(() => (detail.value?.adjustments ?? [])
    .filter(a => a.kind === 'drop' && !a.expired)
    .map(a => ({ code: a.code, name: items.value.find(i => i.code === a.code)?.name ?? a.code })))

  const adjustmentOf = (code: string) => {
    const a = adjustments.value.get(code)
    return a && !a.expired ? a.kind as AdjustmentKind : ''
  }

  async function run(action: () => Promise<void>) {
    saving.value = true
    error.value = ''
    try {
      await action()
      selected.value = null
    }
    catch (e) {
      error.value = errorMessage(e)
    }
    finally {
      saving.value = false
    }
  }

  return {
    selected, open, sheet, terms, done, current, planned, canDrop, dropped, saving, error, adjustmentOf,
    save: (body: { kind: AdjustmentKind, term: string | null }) => run(() => store.adjust(selected.value!, body)),
    undo: () => run(() => store.undo(selected.value!)),
  }
}
