export interface SectionLink { label: string, to: string }
export interface Section { key: string, title: string, links: SectionLink[] }

/** Grupos das páginas públicas; o rodapé e o menu lateral saem daqui. */
export const sections: Section[] = [
  { key: 'product', title: 'Produto', links: [
    { label: 'Universidades', to: '/#universidades' },
    { label: 'Começar meu plano', to: '/app/start' },
  ] },
  { key: 'institutional', title: 'Institucional', links: [
    { label: 'Sobre', to: '/institutional/about' },
    { label: 'Como funciona', to: '/institutional/how-it-works' },
    { label: 'Novidades', to: '/institutional/updates' },
    { label: 'Contato', to: '/institutional/contact' },
  ] },
  { key: 'transparency', title: 'Transparência', links: [
    { label: 'Dados', to: '/transparency/data' },
    { label: 'Privacidade', to: '/transparency/privacy' },
    { label: 'Termos de uso', to: '/transparency/terms' },
    { label: 'Cookies', to: '/transparency/cookies' },
  ] },
]
