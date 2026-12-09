export function hours(value: number) {
  return `${value.toLocaleString('pt-BR')} h`
}

export function count(n: number, one: string, many: string) {
  return `${n} ${n === 1 ? one : many}`
}

export function plain(text: string) {
  return text.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase()
}

export function percent(done: number, required: number) {
  return required <= 0 ? 100 : Math.floor(Math.min(done, required) * 100 / required)
}

export function kindLabel(c: { kind: string, nature: string }) {
  return c.kind === 'Disciplina' ? c.nature : c.kind
}

export function hoursOf(done: number, required: number) {
  return `${hours(Math.min(done, required))} de ${hours(required)}`
}
