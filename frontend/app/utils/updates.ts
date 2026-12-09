export type UpdateKind = 'data' | 'tool' | 'improvement'
export interface Update { id: string, date: string, kind: UpdateKind, title: string, text: string, to?: string }

export const updateKinds: Record<UpdateKind, string> = { data: 'Dados', tool: 'Ferramenta', improvement: 'Melhoria' }

/** Novidades, da mais recente para a mais antiga; a primeira aparece no aviso do topo do site. */
export const updates: Update[] = [
  { id: 'developers', date: '2026-12-08', kind: 'improvement', title: 'Página para desenvolvedores', text: 'Como usar os dados abertos e a API pública, e como contribuir com correções e novas instituições.', to: '/docs/developers' },
  { id: 'what-if', date: '2026-12-08', kind: 'tool', title: 'Simulação "E se?"', text: 'Compare o plano atual com o que acontece se você trancar o próximo semestre ou não passar numa cadeira.', to: '/institutional/how-it-works' },
  { id: 'research', date: '2026-12-08', kind: 'improvement', title: 'Página de pesquisa', text: 'As métricas do Curricular Analytics (bloqueio, atraso e complexidade) calculadas com os dados dos cursos.', to: '/docs/research' },
  { id: 'goal-pdf', date: '2026-12-08', kind: 'tool', title: 'Salvar como PDF', text: 'O plano pode ser salvo em PDF ou impresso, sem os botões e opções da tela.' },
  { id: 'map', date: '2026-12-08', kind: 'tool', title: 'Mapa de pré-requisitos', text: 'Veja o que cada cadeira exige e libera, quantas ela trava e o caminho crítico até a formatura.' },
  { id: 'term-shortcut', date: '2026-12-08', kind: 'improvement', title: 'Atalho "Em que semestre você está?"', text: 'Marque de uma vez as obrigatórias dos semestres anteriores e ajuste só o que ficou para trás.' },
  { id: 'ufc-121', date: '2026-12-08', kind: 'data', title: '121 cursos da UFC', text: 'Todos os campi, com as grades do SIGAA e os pré-requisitos dos projetos pedagógicos. Cursos sem PPC publicado mostram pré-requisitos sugeridos, marcados como não oficiais.', to: '/transparency/data' },
]
