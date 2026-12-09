type Term = { number: number, components: { code: string }[] }

/** O semestre seguinte a um rótulo "AAAA.S" (2030.2 → 2031.1). */
export function nextTerm(label: string) {
  const [year, half] = label.split('.').map(Number)
  return half === 1 ? `${year}.2` : `${year! + 1}.1`
}

/** Cadeiras que caem num semestre posterior no cenário do que no plano atual. */
export function delayedCodes(current: Term[], scenario: Term[]) {
  const termOf = (terms: Term[]) => new Map(terms.flatMap(t => t.components.map(c => [c.code, t.number] as const)))
  const before = termOf(current)
  const after = termOf(scenario)
  return [...before].filter(([code, n]) => (after.get(code) ?? Infinity) > n).map(([code]) => code)
}
