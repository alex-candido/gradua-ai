import type { InstitutionSummary } from '~/types/gradua'

const federal = { category: 'federal', categoryLabel: 'Federal', categoryPlural: 'Federais', organization: 'Universidade' }
const estadual = { category: 'estadual', categoryLabel: 'Estadual', categoryPlural: 'Estaduais', organization: 'Universidade' }
const municipal = { category: 'municipal', categoryLabel: 'Municipal', categoryPlural: 'Municipais', organization: 'Centro universitário' }
const privada = { category: 'privada', categoryLabel: 'Privada', categoryPlural: 'Privadas', organization: 'Universidade' }
const instituto = { category: 'instituto', categoryLabel: 'Instituto Federal', categoryPlural: 'Institutos Federais', organization: 'Instituto' }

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
  { slug: 'urca', acronym: 'URCA', name: 'Universidade Regional do Cariri', city: 'Crato', state: 'CE', courseCount: 28, ...estadual },
  { slug: 'uva', acronym: 'UVA', name: 'Universidade Estadual Vale do Acaraú', city: 'Sobral', state: 'CE', courseCount: 35, ...estadual },
  { slug: 'ifce', acronym: 'IFCE', name: 'Instituto Federal do Ceará', city: 'Fortaleza', state: 'CE', courseCount: 88, ...instituto },
  { slug: 'unifor', acronym: 'UNIFOR', name: 'Universidade de Fortaleza', city: 'Fortaleza', state: 'CE', courseCount: 72, ...privada },
  { slug: 'unichristus', acronym: 'UNICHRISTUS', name: 'Centro Universitário Christus', city: 'Fortaleza', state: 'CE', courseCount: 41, ...privada },
  { slug: 'ifpe', acronym: 'IFPE', name: 'Instituto Federal de Pernambuco', city: 'Recife', state: 'PE', courseCount: 64, ...instituto },
  { slug: 'unicap', acronym: 'UNICAP', name: 'Universidade Católica de Pernambuco', city: 'Recife', state: 'PE', courseCount: 46, ...privada },
  { slug: 'uern', acronym: 'UERN', name: 'Universidade do Estado do Rio Grande do Norte', city: 'Mossoró', state: 'RN', courseCount: 52, ...estadual },
  { slug: 'ifrn', acronym: 'IFRN', name: 'Instituto Federal do Rio Grande do Norte', city: 'Natal', state: 'RN', courseCount: 59, ...instituto },
  { slug: 'uepb', acronym: 'UEPB', name: 'Universidade Estadual da Paraíba', city: 'Campina Grande', state: 'PB', courseCount: 61, ...estadual },
  { slug: 'ufcg', acronym: 'UFCG', name: 'Universidade Federal de Campina Grande', city: 'Campina Grande', state: 'PB', courseCount: 77, ...federal },
  { slug: 'uneb', acronym: 'UNEB', name: 'Universidade do Estado da Bahia', city: 'Salvador', state: 'BA', courseCount: 98, ...estadual },
  { slug: 'ifba', acronym: 'IFBA', name: 'Instituto Federal da Bahia', city: 'Salvador', state: 'BA', courseCount: 54, ...instituto },
  { slug: 'unifesp', acronym: 'UNIFESP', name: 'Universidade Federal de São Paulo', city: 'São Paulo', state: 'SP', courseCount: 58, ...federal },
  { slug: 'unesp', acronym: 'UNESP', name: 'Universidade Estadual Paulista', city: 'São Paulo', state: 'SP', courseCount: 136, ...estadual },
  { slug: 'mackenzie', acronym: 'MACKENZIE', name: 'Universidade Presbiteriana Mackenzie', city: 'São Paulo', state: 'SP', courseCount: 49, ...privada },
  { slug: 'pucsp', acronym: 'PUC-SP', name: 'Pontifícia Universidade Católica de São Paulo', city: 'São Paulo', state: 'SP', courseCount: 44, ...privada },
  { slug: 'uscs', acronym: 'USCS', name: 'Universidade Municipal de São Caetano do Sul', city: 'São Caetano do Sul', state: 'SP', courseCount: 33, ...municipal },
  { slug: 'pucminas', acronym: 'PUC Minas', name: 'Pontifícia Universidade Católica de Minas Gerais', city: 'Belo Horizonte', state: 'MG', courseCount: 82, ...privada },
  { slug: 'ufu', acronym: 'UFU', name: 'Universidade Federal de Uberlândia', city: 'Uberlândia', state: 'MG', courseCount: 87, ...federal },
  { slug: 'ufrj', acronym: 'UFRJ', name: 'Universidade Federal do Rio de Janeiro', city: 'Rio de Janeiro', state: 'RJ', courseCount: 176, ...federal },
  { slug: 'uerj', acronym: 'UERJ', name: 'Universidade do Estado do Rio de Janeiro', city: 'Rio de Janeiro', state: 'RJ', courseCount: 69, ...estadual },
  { slug: 'pucrio', acronym: 'PUC-Rio', name: 'Pontifícia Universidade Católica do Rio de Janeiro', city: 'Rio de Janeiro', state: 'RJ', courseCount: 43, ...privada },
  { slug: 'ufrgs', acronym: 'UFRGS', name: 'Universidade Federal do Rio Grande do Sul', city: 'Porto Alegre', state: 'RS', courseCount: 101, ...federal },
  { slug: 'ufsc', acronym: 'UFSC', name: 'Universidade Federal de Santa Catarina', city: 'Florianópolis', state: 'SC', courseCount: 107, ...federal },
  { slug: 'unb', acronym: 'UnB', name: 'Universidade de Brasília', city: 'Brasília', state: 'DF', courseCount: 139, ...federal },
  { slug: 'ufpa', acronym: 'UFPA', name: 'Universidade Federal do Pará', city: 'Belém', state: 'PA', courseCount: 128, ...federal },
]
