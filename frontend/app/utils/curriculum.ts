import type { CurriculumDetail } from '~/types/gradua'

type Item = CurriculumDetail['components'][number]

export function courseCrumbs(detail: CurriculumDetail) {
  const course = detail.course
  const institutionPath = `/old/institutions/${course.institutionSlug}`
  return [
    { label: 'Início', to: '/' },
    { label: course.institutionAcronym, to: institutionPath },
    { label: course.campusName, to: { path: institutionPath, query: { campus: course.campusSlug } } },
  ]
}

export function curriculumContext(detail: CurriculumDetail) {
  return `${detail.course.institutionAcronym} · ${detail.course.campusName} · Estrutura ${detail.code}`
}

export function termGroups(components: Item[], done: string[]) {
  const mandatory = components.filter(c => c.mandatory && !c.activity && c.suggestedTerm != null)
  const numbers = [...new Set(mandatory.map(c => c.suggestedTerm))].sort((a, b) => a! - b!)
  return numbers.map((n) => {
    const items = mandatory.filter(c => c.suggestedTerm === n)
    const marked = items.filter(c => done.includes(c.code)).length
    return { anchor: `term-${n}`, title: `${n}º semestre`, items, marked, complete: marked === items.length }
  })
}

/** Códigos das obrigatórias (fora atividades) com semestre sugerido anterior a `term`. */
export function mandatoryBefore(components: Item[], term: number) {
  return components
    .filter(c => c.mandatory && !c.activity && c.suggestedTerm != null && c.suggestedTerm < term)
    .map(c => c.code)
}

/** Limites de horas por semestre que o aluno pode escolher, de 64 em 64 até o máximo da estrutura. */
export function hourChoices(minHours: number, maxAllowed: number) {
  const values: number[] = []
  for (let h = Math.max(128, minHours); h < maxAllowed; h += 64) values.push(h)
  values.push(maxAllowed)
  return values
}

