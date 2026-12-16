import { storeToRefs } from 'pinia'
import { toast } from 'vue-sonner'

type Previous = { kind: string, term: string | null } | null

// Arrastar e "Mover para…" (C1, T06): soltar num semestre futuro = fixar a cadeira nele.
export function usePlanDrag() {
  const store = usePlanStore()
  const { detail, curriculum, plan } = storeToRefs(store)
  const dragging = ref<{ code: string, from: string } | null>(null)
  const over = ref<string | null>(null)
  const busy = ref(false)

  const items = computed(() => new Map((curriculum.value?.components ?? []).map(i => [i.code, i])))
  const nameOf = (code: string) => items.value.get(code)?.name ?? code
  const labels = computed(() => (plan.value?.terms ?? []).map(t => t.label))
  const inProgress = computed(() => detail.value?.cycle.terms.find(t => t.status === 'in_progress')?.term ?? null)
  const plannedIn = computed(() => new Map((plan.value?.terms ?? []).flatMap(t => t.components.map(c => [c.code, t.label] as const))))

  const doneOrOngoing = computed(() => new Set([
    ...(detail.value?.done ?? []),
    ...(detail.value?.cycle.terms ?? []).filter(t => t.status === 'in_progress').flatMap(t => t.components.map(c => c.code)),
  ]))

  const draggable = (code: string, status: string) => canDrag(status, !!items.value.get(code)?.activity)
  // Semestres para onde a cadeira pode ir; `blocked` = o pré-requisito que ainda não vem antes dele.
  function optionsOf(code: string, from: string) {
    const prerequisites = items.value.get(code)?.prerequisites ?? []
    return dropTargets(labels.value, from, inProgress.value).map((term) => {
      const missing = missingPrerequisite(prerequisites, term, plannedIn.value, doneOrOngoing.value)
      return { term, blocked: missing ? nameOf(missing) : null }
    })
  }
  const options = computed(() => dragging.value ? optionsOf(dragging.value.code, dragging.value.from) : [])
  const targets = computed(() => new Set(options.value.filter(o => !o.blocked).map(o => o.term)))

  function start(code: string, from: string, event: DragEvent) {
    dragging.value = { code, from }
    event.dataTransfer?.setData('text/plain', code)
    if (event.dataTransfer) event.dataTransfer.effectAllowed = 'move'
  }
  function end() {
    dragging.value = null
    over.value = null
  }
  function enter(term: string, event: DragEvent) {
    if (!targets.value.has(term)) {
      over.value = null
      return
    }
    event.preventDefault()
    if (event.dataTransfer) event.dataTransfer.dropEffect = 'move'
    over.value = term
  }
  function drop(term: string) {
    const moving = dragging.value
    end()
    if (moving && term !== moving.from) move(moving.code, term)
  }

  // Volta ao ajuste que havia antes de soltar (ou a nenhum).
  async function restore(code: string, previous: Previous) {
    if (previous) await store.adjust(code, previous)
    else await store.undo(code)
  }

  async function move(code: string, to: string) {
    if (busy.value) return
    const current = detail.value?.adjustments.find(a => a.code === code && !a.expired)
    const previous: Previous = current ? { kind: current.kind, term: current.term ?? null } : null
    const before = new Map(plannedIn.value)
    busy.value = true
    try {
      await store.adjust(code, { kind: 'pin', term: to })
      const outcome = plan.value?.adjustments.find(a => a.kind === 'add' && a.code === code)
      if (outcome && !outcome.applied) {
        await restore(code, previous)
        toast.error(`Não deu para pôr ${nameOf(code)} em ${to}`, { description: reasonOf(code, to, before) })
        return
      }
      const moved = (outcome?.moved ?? []).filter(c => before.get(c) !== plannedIn.value.get(c))
      toast.success(`${nameOf(code)} foi para ${to}`, {
        duration: 8000,
        description: movedText(moved),
        action: { label: 'Desfazer', onClick: () => restore(code, previous).catch(e => toast.error(errorMessage(e))) },
      })
    }
    catch (e) {
      toast.error(errorMessage(e))
    }
    finally {
      busy.value = false
    }
  }

  // "Também mudaram: Grafos (2028.2), Redes (2029.1), Compiladores (2029.2) e mais 4."
  function movedText(moved: string[]) {
    if (!moved.length) return undefined
    const shown = moved.slice(0, 3).map(c => `${nameOf(c)} (${plannedIn.value.get(c) ?? 'fora do plano'})`).join(', ')
    const more = moved.length > 3 ? ` e mais ${moved.length - 3}` : ''
    return `Também ${moved.length === 1 ? 'mudou' : 'mudaram'}: ${shown}${more}.`
  }

  function reasonOf(code: string, to: string, plannedBefore: Map<string, string>) {
    const missing = missingPrerequisite(items.value.get(code)?.prerequisites ?? [], to, plannedBefore, doneOrOngoing.value)
    return missing
      ? `${nameOf(missing)} precisa vir antes.`
      : `${to} já está no limite de horas ou de cadeiras.`
  }

  // Estado da coluna durante o arrasto e as horas que ela teria com a cadeira.
  function dropState(term: { name: string, when: string }) {
    if (!dragging.value || term.name === dragging.value.from) return ''
    if (!targets.value.has(term.name)) return 'off'
    return over.value === term.name ? 'over' : 'target'
  }
  const dropNote = (term: string) => {
    const blocked = options.value.find(o => o.term === term)?.blocked
    return blocked ? `Falta ${blocked} antes` : ''
  }
  const draggedHours = computed(() => (dragging.value && items.value.get(dragging.value.code)?.hours) || 0)

  return { dragging, over, busy, targets, draggable, optionsOf, start, end, enter, drop, move, dropState, dropNote, draggedHours }
}
