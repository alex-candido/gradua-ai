export type UpdateKind = 'data' | 'tool' | 'improvement'
export interface Update { id: string, date: string, kind: UpdateKind, title: string, text: string, to?: string }

export const updateKinds: Record<UpdateKind, string> = { data: 'Dados', tool: 'Ferramenta', improvement: 'Melhoria' }

/** Novidades, da mais recente para a mais antiga; a primeira aparece no aviso do topo do site. */
export const updates: Update[] = [
  { id: 'gradua-ai', date: '2026-12-09', kind: 'improvement', title: 'Gradua Aí no ar', text: 'O planejador do Integra Universidade ganhou nome novo e vai virar uma ferramenta para acompanhar o curso inteiro: conta, plano salvo e o ciclo de cada semestre.', to: '/institutional/about' },
  { id: 'ufc-121', date: '2026-12-08', kind: 'data', title: '121 cursos da UFC', text: 'Todos os campi, com as grades do SIGAA e os pré-requisitos dos projetos pedagógicos. Cursos sem PPC publicado mostram pré-requisitos sugeridos, marcados como não oficiais.', to: '/transparency/data' },
]
