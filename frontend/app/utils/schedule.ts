// Horários da semana (B2): o código do SIGAA (24M12), a frase da prévia e os choques.
export interface ClassSlot { shift: string, slot: number, startsAt: string, endsAt: string }
export interface Meeting { weekday: number, startsAt: string, endsAt: string, room?: string | null }
export interface CourseMeetings { code: string, meetings: Meeting[] }
export interface Clash { weekday: number, startsAt: string, endsAt: string, codes: string[] }
export type SigaaError = 'empty' | 'format' | 'slot'

export const WEEKDAYS = ['segunda', 'terça', 'quarta', 'quinta', 'sexta', 'sábado'] as const

// No SIGAA os dias vão de 2 (segunda) a 7 (sábado); aqui, de 1 a 6.
const BLOCK = /^([2-7]+)([MTN])([1-6]+)$/
const BLOCK_IN_TEXT = /\b[2-7]+[MTNmtn][1-6]+\b/g
const COURSE_CODE = /\b[A-Z]{2,4}\d{3,4}\b/

export function parseSigaa(code: string, slots: ClassSlot[]): { meetings: Meeting[], error?: SigaaError } {
  const blocks = code.trim().toUpperCase().split(/\s+/).filter(Boolean)
  if (!blocks.length) return { meetings: [], error: 'empty' }
  const meetings: Meeting[] = []
  for (const block of blocks) {
    const match = BLOCK.exec(block)
    if (!match) return { meetings: [], error: 'format' }
    const [, days = '', shift = '', numbers = ''] = match
    const found = [...new Set(numbers.split('').map(Number))].sort((a, b) => a - b)
      .map(n => slots.find(s => s.shift === shift && s.slot === n))
    if (found.some(s => !s)) return { meetings: [], error: 'slot' }
    const runs = consecutiveRuns(found as ClassSlot[])
    for (const day of [...new Set(days.split('').map(Number))].sort((a, b) => a - b)) {
      for (const run of runs) meetings.push({ weekday: day - 1, startsAt: run[0]!.startsAt, endsAt: run[run.length - 1]!.endsAt })
    }
  }
  meetings.sort((a, b) => a.weekday - b.weekday || a.startsAt.localeCompare(b.startsAt))
  return { meetings }
}

// Horários seguidos (M1, M2) viram uma aula só; um buraco (M1, M3) separa.
function consecutiveRuns(slots: ClassSlot[]): ClassSlot[][] {
  const runs: ClassSlot[][] = []
  for (const slot of slots) {
    const last = runs[runs.length - 1]
    if (last && last[last.length - 1]!.slot === slot.slot - 1) last.push(slot)
    else runs.push([slot])
  }
  return runs
}

export function hourLabel(time: string) {
  const [h = '0', m = '00'] = time.split(':')
  return `${Number(h)}h${m === '00' ? '' : m}`
}

// "segunda e quarta, 8h–10h; sexta, 15h30–17h30"
export function describeMeetings(meetings: Meeting[]) {
  const byTime = new Map<string, number[]>()
  for (const m of meetings) {
    const key = `${hourLabel(m.startsAt)}–${hourLabel(m.endsAt)}`
    byTime.set(key, [...(byTime.get(key) ?? []), m.weekday])
  }
  return [...byTime.entries()].map(([time, days]) => `${joinPt(days.map(d => WEEKDAYS[d - 1] ?? ''))}, ${time}`).join('; ')
}

function joinPt(items: string[]) {
  return items.length < 2 ? items.join('') : `${items.slice(0, -1).join(', ')} e ${items[items.length - 1]}`
}

// Duas aulas no mesmo dia se chocam quando uma começa antes de a outra terminar.
export function findClashes(courses: CourseMeetings[]): Clash[] {
  const all = courses.flatMap(c => c.meetings.map(m => ({ code: c.code, ...m })))
  const clashes: Clash[] = []
  all.forEach((a, i) => all.slice(i + 1).forEach((b) => {
    if (a.weekday !== b.weekday || a.code === b.code || a.startsAt >= b.endsAt || b.startsAt >= a.endsAt) return
    clashes.push({
      weekday: a.weekday,
      startsAt: a.startsAt > b.startsAt ? a.startsAt : b.startsAt,
      endsAt: a.endsAt < b.endsAt ? a.endsAt : b.endsAt,
      codes: [a.code, b.code],
    })
  }))
  return clashes
}

// A lista do comprovante de matrícula: cada linha com o código da cadeira e o código de horário.
export function matchEnrollmentList(text: string, termCodes: string[], slots: ClassSlot[]) {
  const matched: { code: string, schedule: string, meetings: Meeting[] }[] = []
  const unknown: string[] = []
  for (const line of text.split(/\r?\n/)) {
    const code = COURSE_CODE.exec(line.toUpperCase())?.[0]
    const schedule = (line.match(BLOCK_IN_TEXT) ?? []).join(' ').toUpperCase()
    if (!code || !schedule) continue
    if (!termCodes.includes(code)) {
      unknown.push(code)
      continue
    }
    const parsed = parseSigaa(schedule, slots)
    if (!parsed.error) matched.push({ code, schedule, meetings: parsed.meetings })
  }
  return { matched, unknown }
}
