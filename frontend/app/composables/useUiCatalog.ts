import { toast } from 'vue-sonner'

export function useUiCatalog() {
  const sections = [
    { id: 'domain', label: 'Domínio' },
    { id: 'buttons', label: 'Botões' }, { id: 'fields', label: 'Campos' }, { id: 'choices', label: 'Escolhas' }, { id: 'auth', label: 'Entrada' },
    { id: 'feedback', label: 'Avisos e situação' }, { id: 'overlays', label: 'Sobreposições' },
    { id: 'navigation', label: 'Navegação' }, { id: 'data', label: 'Dados' }, { id: 'loading', label: 'Carregando' },
  ]
  const form = reactive({ name: '', email: 'ana@exemplo.com', campus: 'pici', notify: true, consent: false, scope: 'progress', password: '', newPassword: 'senha', accepted: false })
  const authViews = [
    { label: 'Entrar', query: { auth: 'login' } }, { label: 'Criar conta', query: { auth: 'signup' } },
    { label: 'Salve seu plano', query: { auth: 'signup', intent: 'save' } }, { label: 'Esqueci a senha', query: { auth: 'forgot' } },
    { label: 'Nova senha', query: { auth: 'reset', token: 'exemplo' } }, { label: 'Link de confirmação inválido', query: { auth: 'confirm', token: 'exemplo' } },
    { label: 'Aceite', query: { auth: 'consent' } }, { label: 'Conta arquivada', query: { auth: 'restore' } }, { label: 'Erro do Google', query: { auth: 'login', error: 'google' } },
  ]
  const progress = ref(38)
  const step = ref(2)
  const steps = ['Universidade', 'Curso', 'Estrutura', 'Ingresso', 'O que já cursou']
  const rows = [
    { code: 'CK0211', name: 'Fundamentos de Programação', hours: 64, status: 'Feita' },
    { code: 'CB0704', name: 'Cálculo Diferencial e Integral II', hours: 96, status: 'Em curso' },
    { code: 'CK0117', name: 'Sistemas Operacionais', hours: 64, status: 'Bloqueada' },
  ]
  const notify = () => toast.success('Plano salvo', { description: 'Formatura prevista em 2030.1' })
  const notifyError = () => toast.error('Não deu certo', { description: 'Tente de novo em instantes.' })
  const chips = [
    { name: 'Cálculo I', code: 'CB0703', hours: 96, status: 'done' },
    { name: 'Estruturas de Dados', code: 'CK0109', hours: 64, status: 'current' },
    { name: 'Redes de Computadores', code: 'CK0117', hours: 64, status: 'planned', pinned: true },
    { name: 'Banco de Dados', code: 'CK0114', hours: 64, status: 'available' },
    { name: 'Compiladores', code: 'CK0115', hours: 64, status: 'blocked' },
    { name: 'Física II', code: 'CB0602', hours: 64, status: 'failed', detail: 'Exige: Física I, Cálculo I' },
  ] as const
  const terms = [
    { key: '2026.1', count: 3, name: '2026.1', when: 'past', hours: 352, limit: 0, items: [{ name: 'Cálculo I', status: 'done' }, { name: 'Física I', status: 'done' }, { name: 'Física II', status: 'failed' }] },
    { key: '2026.2', count: 3, name: '2026.2', when: 'current', hours: 384, limit: 0, items: [{ name: 'Estruturas de Dados', status: 'current' }, { name: 'Cálculo II', status: 'current' }, { name: 'Física II', status: 'current' }] },
    { key: '2027.1', count: 3, name: '2027.1', when: 'future', hours: 448, limit: 416, items: [{ name: 'Redes de Computadores', status: 'planned' }, { name: 'Banco de Dados', status: 'available' }, { name: 'Compiladores', status: 'blocked' }] },
    { key: '2027.2', count: 2, name: '2027.2', when: 'future', hours: 128, limit: 0, items: [{ name: 'Compiladores', status: 'planned' }, { name: 'Sistemas Operacionais', status: 'planned' }] },
    { key: '2028.1', count: 2, name: '2028.1', when: 'future', hours: 128, limit: 0, items: [{ name: 'TCC I', status: 'planned' }, { name: 'Estágio', status: 'planned' }] },
  ] as const
  return { chips, terms, sections, form, authViews, progress, step, steps, rows, notify, notifyError }
}
