import type { InstitutionSummary } from '~/types/gradua'

const federal = { category: 'federal', categoryLabel: 'Federal', categoryPlural: 'Federais', organization: 'Universidade' }
const estadual = { category: 'estadual', categoryLabel: 'Estadual', categoryPlural: 'Estaduais', organization: 'Universidade' }

export const mockInstitutions: InstitutionSummary[] = [
  { slug: 'ufc', acronym: 'UFC', name: 'Universidade Federal do Ceará', city: 'Fortaleza', state: 'CE', courseCount: 121, ...federal },
  { slug: 'uece', acronym: 'UECE', name: 'Universidade Estadual do Ceará', city: 'Fortaleza', state: 'CE', courseCount: 74, ...estadual },
  { slug: 'ufca', acronym: 'UFCA', name: 'Universidade Federal do Cariri', city: 'Juazeiro do Norte', state: 'CE', courseCount: 23, ...federal },
  { slug: 'unilab', acronym: 'UNILAB', name: 'Universidade da Integração Internacional da Lusofonia Afro-Brasileira', city: 'Redenção', state: 'CE', courseCount: 31, ...federal },
  { slug: 'ufpe', acronym: 'UFPE', name: 'Universidade Federal de Pernambuco', city: 'Recife', state: 'PE', courseCount: 108, ...federal },
  { slug: 'upe', acronym: 'UPE', name: 'Universidade de Pernambuco', city: 'Recife', state: 'PE', courseCount: 57, ...estadual },
  { slug: 'ufrn', acronym: 'UFRN', name: 'Universidade Federal do Rio Grande do Norte', city: 'Natal', state: 'RN', courseCount: 96, ...federal },
  { slug: 'ufpb', acronym: 'UFPB', name: 'Universidade Federal da Paraíba', city: 'João Pessoa', state: 'PB', courseCount: 124, ...federal },
  { slug: 'ufba', acronym: 'UFBA', name: 'Universidade Federal da Bahia', city: 'Salvador', state: 'BA', courseCount: 113, ...federal },
  { slug: 'usp', acronym: 'USP', name: 'Universidade de São Paulo', city: 'São Paulo', state: 'SP', courseCount: 183, ...estadual },
  { slug: 'unicamp', acronym: 'UNICAMP', name: 'Universidade Estadual de Campinas', city: 'Campinas', state: 'SP', courseCount: 66, ...estadual },
  { slug: 'ufmg', acronym: 'UFMG', name: 'Universidade Federal de Minas Gerais', city: 'Belo Horizonte', state: 'MG', courseCount: 91, ...federal },
]
