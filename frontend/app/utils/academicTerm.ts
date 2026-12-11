export function currentTerm(date = new Date()) {
  return `${date.getFullYear()}.${date.getMonth() < 6 ? 1 : 2}`
}

export function termIndex(term: string) {
  const [year, half] = term.split('.').map(Number)
  return year! * 2 + (half! - 1)
}

export function termFromIndex(index: number) {
  return `${Math.floor(index / 2)}.${(index % 2) + 1}`
}

export function recentTerms(count: number, from = currentTerm()) {
  const start = termIndex(from)
  return Array.from({ length: count }, (_, i) => termFromIndex(start - i))
}

export function semesterNumber(entry: string, now = currentTerm()) {
  return termIndex(now) - termIndex(entry) + 1
}
