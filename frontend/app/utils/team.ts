/** Equipe do Integra (do trabalho final de POO, SMD0017 · UFC). */
export const team = [
  { name: 'Alex Candido Mourão', course: 'Engenharia de Computação · UFC', role: 'Desenvolvedor' },
  { name: 'Ícaro Adriano de Santana Marreira', course: 'Engenharia de Computação · UFC', role: 'Desenvolvedor' },
  { name: 'José Herbet Vieira Câmara', course: 'Engenharia Elétrica · UFC', role: 'Desenvolvedor' },
]
export const initials = (name: string) => name.split(' ').filter(w => w.length > 2).slice(0, 2).map(w => w[0]).join('')
