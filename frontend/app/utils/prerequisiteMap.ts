import type { CurriculumItem } from '~/types/gradua'

type Item = Pick<CurriculumItem, 'code' | 'prerequisites' | 'suggestedPrerequisites'>
export type MapState = 'done' | 'available' | 'blocked'

function requires(item: Item) {
  return [...item.prerequisites, ...item.suggestedPrerequisites]
}

/** Para cada cadeira, as que ela libera diretamente (dentro da lista). */
export function dependents(items: Item[]) {
  const codes = new Set(items.map(i => i.code))
  const map = new Map<string, string[]>(items.map(i => [i.code, []]))
  for (const item of items) {
    for (const req of requires(item)) {
      if (codes.has(req)) map.get(req)!.push(item.code)
    }
  }
  return map
}

function walk(start: string, next: (code: string) => string[]) {
  const seen = new Set<string>()
  const stack = [...next(start)]
  while (stack.length) {
    const code = stack.pop()!
    if (seen.has(code)) continue
    seen.add(code)
    stack.push(...next(code))
  }
  return seen
}

/** Tudo o que depende de `code`, direta ou indiretamente. */
export function unlocked(items: Item[], code: string) {
  const deps = dependents(items)
  return walk(code, c => deps.get(c) ?? [])
}

/** Tudo o que `code` exige, direta ou indiretamente. */
export function required(items: Item[], code: string) {
  const byCode = new Map(items.map(i => [i.code, i]))
  return walk(code, c => (byCode.get(c) ? requires(byCode.get(c)!).filter(r => byCode.has(r)) : []))
}

export function unlockCounts(items: Item[]) {
  return new Map(items.map(i => [i.code, unlocked(items, i.code).size]))
}

export function mapState(item: Item, done: string[]): MapState {
  if (done.includes(item.code)) return 'done'
  return item.prerequisites.every(code => done.includes(code)) ? 'available' : 'blocked'
}

/** A maior cadeia de pré-requisitos entre as cadeiras ainda não cursadas. */
export function criticalPath(items: Item[], done: string[]) {
  const open = items.filter(i => !done.includes(i.code))
  const byCode = new Map(open.map(i => [i.code, i]))
  const memo = new Map<string, string[]>()
  const longest = (code: string, trail: Set<string>): string[] => {
    if (memo.has(code)) return memo.get(code)!
    if (trail.has(code)) return []
    trail.add(code)
    let best: string[] = []
    for (const req of requires(byCode.get(code)!)) {
      if (!byCode.has(req)) continue
      const path = longest(req, trail)
      if (path.length > best.length) best = path
    }
    trail.delete(code)
    const result = [...best, code]
    memo.set(code, result)
    return result
  }
  return open.reduce<string[]>((best, i) => {
    const path = longest(i.code, new Set())
    return path.length > best.length ? path : best
  }, [])
}

/**
 * Métricas do Curricular Analytics (Heileman et al., 2018): fator de bloqueio (quantas cadeiras dependem dela),
 * fator de atraso (a maior cadeia de pré-requisitos que passa por ela) e complexidade estrutural (a soma dos dois).
 */
export function curricularMetrics(items: Item[]) {
  const byCode = new Map(items.map(i => [i.code, i]))
  const deps = dependents(items)
  const memo = { into: new Map<string, number>(), from: new Map<string, number>() }
  const into = (code: string, trail = new Set<string>()): number => {
    if (memo.into.has(code)) return memo.into.get(code)!
    if (trail.has(code)) return 0
    trail.add(code)
    const reqs = requires(byCode.get(code)!).filter(r => byCode.has(r))
    const value = 1 + Math.max(0, ...reqs.map(r => into(r, trail)))
    trail.delete(code)
    memo.into.set(code, value)
    return value
  }
  const from = (code: string, trail = new Set<string>()): number => {
    if (memo.from.has(code)) return memo.from.get(code)!
    if (trail.has(code)) return 0
    trail.add(code)
    const value = 1 + Math.max(0, ...(deps.get(code) ?? []).map(d => from(d, trail)))
    trail.delete(code)
    memo.from.set(code, value)
    return value
  }
  const rows = items.map((i) => {
    const blocking = unlocked(items, i.code).size
    const delay = into(i.code) + from(i.code) - 1
    return { code: i.code, blocking, delay, complexity: blocking + delay }
  })
  return {
    rows,
    complexity: rows.reduce((s, r) => s + r.complexity, 0),
    longestChain: Math.max(0, ...rows.map(r => r.delay)),
  }
}
