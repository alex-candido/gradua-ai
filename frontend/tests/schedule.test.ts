import { describe, expect, test } from 'bun:test'
import { describeMeetings, findClashes, matchEnrollmentList, parseSigaa, type ClassSlot } from '../app/utils/schedule'

const SLOTS: ClassSlot[] = [
  { shift: 'M', slot: 1, startsAt: '08:00', endsAt: '09:00' },
  { shift: 'M', slot: 2, startsAt: '09:00', endsAt: '10:00' },
  { shift: 'M', slot: 3, startsAt: '10:00', endsAt: '11:00' },
  { shift: 'M', slot: 4, startsAt: '11:00', endsAt: '12:00' },
  { shift: 'T', slot: 3, startsAt: '15:30', endsAt: '16:30' },
  { shift: 'T', slot: 4, startsAt: '16:30', endsAt: '17:30' },
]

describe('parseSigaa', () => {
  test('um bloco: dias, turno e horários seguidos viram uma aula por dia', () => {
    expect(parseSigaa('24M12', SLOTS)).toEqual({ meetings: [
      { weekday: 1, startsAt: '08:00', endsAt: '10:00' },
      { weekday: 3, startsAt: '08:00', endsAt: '10:00' },
    ] })
  })

  test('vários blocos somam aulas', () => {
    expect(parseSigaa('2M12 6T34', SLOTS).meetings).toEqual([
      { weekday: 1, startsAt: '08:00', endsAt: '10:00' },
      { weekday: 5, startsAt: '15:30', endsAt: '17:30' },
    ])
  })

  test('horários separados no mesmo turno viram duas aulas', () => {
    expect(parseSigaa('3M14', SLOTS).meetings).toEqual([
      { weekday: 2, startsAt: '08:00', endsAt: '09:00' },
      { weekday: 2, startsAt: '11:00', endsAt: '12:00' },
    ])
  })

  test('sábado é o dia 7 do SIGAA', () => {
    expect(parseSigaa('7M1', SLOTS).meetings).toEqual([{ weekday: 6, startsAt: '08:00', endsAt: '09:00' }])
  })

  test('aceita minúsculas e espaços sobrando', () => {
    expect(parseSigaa('  24m12 ', SLOTS).meetings).toHaveLength(2)
  })

  test('código fora do formato', () => {
    expect(parseSigaa('segunda 8h', SLOTS).error).toBe('format')
    expect(parseSigaa('8M12', SLOTS).error).toBe('format')
    expect(parseSigaa('', SLOTS).error).toBe('empty')
  })

  test('horário que o quadro não tem', () => {
    expect(parseSigaa('2T12', SLOTS).error).toBe('slot')
  })
})

describe('describeMeetings', () => {
  test('junta os dias com o mesmo horário', () => {
    expect(describeMeetings(parseSigaa('24M12', SLOTS).meetings)).toBe('segunda e quarta, 8h–10h')
  })

  test('horários diferentes ficam separados', () => {
    expect(describeMeetings(parseSigaa('2M12 6T34', SLOTS).meetings)).toBe('segunda, 8h–10h; sexta, 15h30–17h30')
  })
})

describe('findClashes', () => {
  test('aulas que se cruzam no mesmo dia', () => {
    const clashes = findClashes([
      { code: 'CK0001', meetings: [{ weekday: 1, startsAt: '08:00', endsAt: '10:00' }] },
      { code: 'CK0003', meetings: [{ weekday: 1, startsAt: '09:00', endsAt: '11:00' }, { weekday: 2, startsAt: '09:00', endsAt: '11:00' }] },
    ])
    expect(clashes).toEqual([{ weekday: 1, startsAt: '09:00', endsAt: '10:00', codes: ['CK0001', 'CK0003'] }])
  })

  test('uma aula que termina quando a outra começa não é choque', () => {
    expect(findClashes([
      { code: 'CK0001', meetings: [{ weekday: 1, startsAt: '08:00', endsAt: '10:00' }] },
      { code: 'CK0003', meetings: [{ weekday: 1, startsAt: '10:00', endsAt: '12:00' }] },
    ])).toEqual([])
  })
})

describe('matchEnrollmentList', () => {
  test('casa cada linha do comprovante pelo código da cadeira', () => {
    const text = 'CK0001 - FUNDAMENTOS DE PROGRAMAÇÃO  Turma 01  24M12\nCK0099 - OUTRA  35T34\nlinha sem nada'
    const result = matchEnrollmentList(text, ['CK0001', 'CK0003'], SLOTS)
    expect(result.matched).toEqual([{ code: 'CK0001', schedule: '24M12', meetings: parseSigaa('24M12', SLOTS).meetings }])
    expect(result.unknown).toEqual(['CK0099'])
  })
})
