export type PlannedTerm = { label: string, components: { code: string }[] }
export type Move = { from: string | null, to: string | null }

/** Cadeiras que estão em outro semestre no cenário do que no principal; `null` = fora do plano (spec C1, seção 5). */
export function movedComponents(main: PlannedTerm[], scenario: PlannedTerm[]) {
  const termOf = (terms: PlannedTerm[]) => new Map(terms.flatMap(t => t.components.map(c => [c.code, t.label] as const)))
  const before = termOf(main)
  const after = termOf(scenario)
  const moved = new Map<string, Move>()
  for (const code of new Set([...before.keys(), ...after.keys()])) {
    const from = before.get(code) ?? null
    const to = after.get(code) ?? null
    if (from !== to) moved.set(code, { from, to })
  }
  return new Map([...moved].sort(([a], [b]) => a.localeCompare(b)))
}

/** Só a cadeira planejada arrasta: feita e em curso já têm semestre, e atividade conta horas ao longo do curso. */
export function canDrag(status: string, activity: boolean) {
  return status === 'planned' && !activity
}

/** Onde dá para soltar: os semestres do plano depois do semestre em curso, menos o de onde a cadeira sai. */
export function dropTargets(terms: string[], from: string, inProgress?: string | null) {
  return terms.filter(label => label !== from && (!inProgress || label > inProgress))
}

/**
 * Por que a cadeira não coube no semestre: o primeiro pré-requisito que não está feito, em curso
 * ou planejado antes dele; `null` quando os pré-requisitos estão em dia (aí é falta de espaço).
 */
export function missingPrerequisite(prerequisites: string[], target: string, plannedIn: Map<string, string>, before: Set<string>) {
  return prerequisites.find((code) => {
    if (before.has(code)) return false
    const term = plannedIn.get(code)
    return !term || term >= target
  }) ?? null
}
