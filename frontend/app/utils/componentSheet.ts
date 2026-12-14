import type { CurriculumItem } from '~/types/gradua'

export function badgeOf(item: CurriculumItem) {
  if (item.activity) return item.kind
  if (item.mandatory) return item.suggestedTerm ? `Obrigatória · ${item.suggestedTerm}º semestre` : 'Obrigatória'
  return 'Optativa'
}

// O que a folha da cadeira mostra: dados da cadeira, o que ela exige e o que libera (página do curso e /app).
export function componentSheet(items: CurriculumItem[], code: string | null) {
  const byCode = new Map(items.map(i => [i.code, i]))
  const item = code ? byCode.get(code) : undefined
  if (!item) return null
  const linked = (codes: string[]) => codes.map(c => ({ code: c, name: byCode.get(c)?.name ?? c }))
  return {
    item: { code: item.code, name: item.name, hours: item.hours, badge: badgeOf(item) },
    requires: linked(item.prerequisites),
    suggested: linked(item.suggestedPrerequisites),
    unlocks: linked(items.filter(i => i.prerequisites.includes(item.code) || i.suggestedPrerequisites.includes(item.code)).map(i => i.code)),
  }
}
