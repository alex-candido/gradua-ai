import type { AdjustmentKind, CurrentAdjustment } from '~/components/domain/AdjustmentForm.vue'

const KIND_LABELS: Record<AdjustmentKind, string> = { pin: 'Fixar em…', defer: 'Adiar para…', drop: 'Tirar do plano' }

// Estado do formulário de ajuste da folha da cadeira; reabre sempre a partir do ajuste salvo.
export function useAdjustmentForm(props: { terms: string[], planned: string | null, current: CurrentAdjustment | null, canDrop: boolean }) {
  const kind = ref<AdjustmentKind>('pin')
  const term = ref<string>('')

  function reset() {
    kind.value = props.current?.kind ?? 'pin'
    const saved = props.current?.term
    term.value = (saved && props.terms.includes(saved) ? saved : null) ?? props.planned ?? props.terms[0] ?? ''
  }
  watch(() => [props.current, props.planned, props.terms], reset, { immediate: true, deep: true })

  const kinds = computed(() => (Object.keys(KIND_LABELS) as AdjustmentKind[])
    .filter(k => k !== 'drop' || props.canDrop)
    .map(value => ({ value, label: KIND_LABELS[value] })))

  const status = computed(() => {
    const c = props.current
    if (c?.kind === 'pin') return `Fixada em ${c.term}`
    if (c?.kind === 'defer') return `Adiada para ${c.term} ou depois`
    if (c?.kind === 'drop') return 'Fora do plano'
    return props.planned ? `No seu plano: ${props.planned}` : 'Ainda fora do plano'
  })

  const changed = computed(() => {
    const c = props.current
    if (!c) return true
    return c.kind !== kind.value || (kind.value !== 'drop' && c.term !== term.value)
  })

  return { kind, term, kinds, status, changed }
}
