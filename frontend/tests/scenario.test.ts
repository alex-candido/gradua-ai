import { describe, expect, test } from 'bun:test'
import { canDrag, dropTargets, missingPrerequisite, movedComponents } from '../app/utils/scenario'

const term = (label: string, ...codes: string[]) => ({ label, components: codes.map(code => ({ code })) })

describe('movedComponents', () => {
  test('nada muda quando o cenário é igual ao principal', () => {
    const plan = [term('2027.1', 'CK0001'), term('2027.2', 'CK0002')]
    expect(movedComponents(plan, plan).size).toBe(0)
  })

  test('cadeira adiada ou adiantada diz de onde para onde', () => {
    const main = [term('2027.1', 'CK0001', 'CK0003'), term('2027.2', 'CK0002')]
    const scenario = [term('2027.1', 'CK0002'), term('2027.2', 'CK0001', 'CK0003')]
    expect(movedComponents(main, scenario)).toEqual(new Map([
      ['CK0001', { from: '2027.1', to: '2027.2' }],
      ['CK0002', { from: '2027.2', to: '2027.1' }],
      ['CK0003', { from: '2027.1', to: '2027.2' }],
    ]))
  })

  test('cadeira que saiu do plano ou que só existe no cenário', () => {
    const main = [term('2027.1', 'CK0001', 'CK0004')]
    const scenario = [term('2027.1', 'CK0001', 'CK0005')]
    expect(movedComponents(main, scenario)).toEqual(new Map([
      ['CK0004', { from: '2027.1', to: null }],
      ['CK0005', { from: null, to: '2027.1' }],
    ]))
  })
})

describe('canDrag', () => {
  test('só a cadeira planejada que não é atividade', () => {
    expect(canDrag('planned', false)).toBe(true)
    expect(canDrag('done', false)).toBe(false)
    expect(canDrag('current', false)).toBe(false)
    expect(canDrag('planned', true)).toBe(false)
  })
})

describe('dropTargets', () => {
  const terms = ['2027.1', '2027.2', '2028.1', '2028.2']

  test('todos os semestres do plano, menos o de onde a cadeira sai', () => {
    expect(dropTargets(terms, '2027.2')).toEqual(['2027.1', '2028.1', '2028.2'])
  })

  test('nem o semestre em curso nem os anteriores a ele', () => {
    expect(dropTargets(['2027.1', ...terms.slice(1)], '2028.1', '2027.1')).toEqual(['2027.2', '2028.2'])
  })
})

describe('missingPrerequisite', () => {
  const planned = new Map([['CK0002', '2027.1'], ['CK0003', '2027.2']])
  const before = new Set(['CK0001'])

  test('pré-requisito feito, em curso ou planejado antes do destino: nada falta', () => {
    expect(missingPrerequisite(['CK0001', 'CK0002'], '2027.2', planned, before)).toBeNull()
  })

  test('pré-requisito no mesmo semestre do destino ou depois dele', () => {
    expect(missingPrerequisite(['CK0002'], '2027.1', planned, before)).toBe('CK0002')
    expect(missingPrerequisite(['CK0001', 'CK0003'], '2027.2', planned, before)).toBe('CK0003')
  })

  test('pré-requisito fora do plano', () => {
    expect(missingPrerequisite(['CK0009'], '2028.1', planned, before)).toBe('CK0009')
  })
})
