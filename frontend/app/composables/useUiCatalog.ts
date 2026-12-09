import { toast } from 'vue-sonner'

export function useUiCatalog() {
  const sections = [
    { id: 'buttons', label: 'Botões' }, { id: 'fields', label: 'Campos' }, { id: 'choices', label: 'Escolhas' },
    { id: 'feedback', label: 'Avisos e situação' }, { id: 'overlays', label: 'Sobreposições' },
    { id: 'navigation', label: 'Navegação' }, { id: 'data', label: 'Dados' }, { id: 'loading', label: 'Carregando' },
  ]
  const form = reactive({ name: '', email: 'ana@exemplo.com', campus: 'pici', notify: true, consent: false, scope: 'progress' })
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
  return { sections, form, progress, step, steps, rows, notify, notifyError }
}
