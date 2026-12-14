export type AuthView = 'login' | 'signup' | 'forgot' | 'reset' | 'confirm' | 'consent' | 'restore'

const views: AuthView[] = ['login', 'signup', 'forgot', 'reset', 'confirm', 'consent', 'restore']
const DAY = 24 * 60 * 60 * 1000
const RESEND_SECONDS = 60

const copy: Record<AuthView, { title: string, description: string }> = {
  login: { title: 'Entrar', description: 'Que bom te ver de novo.' },
  signup: { title: 'Criar conta', description: 'De graça e leva menos de um minuto.' },
  forgot: { title: 'Esqueci a senha', description: 'Digite o e-mail da conta e enviamos um link para criar uma nova senha.' },
  reset: { title: 'Nova senha', description: 'Escolha a senha que você vai usar daqui em diante.' },
  confirm: { title: 'Confirmar e-mail', description: 'Estamos conferindo o link que você abriu.' },
  consent: { title: 'Antes de continuar', description: 'Para usar sua conta, precisamos que você aceite os termos de uso e a política de privacidade.' },
  restore: { title: '', description: '' },
}

// Conta arquivada: os dias que faltam e a data em que é apagada de vez (no /ui, sem conta arquivada, um exemplo de 30 dias).
function restoreHeading(deletesAt: string | null | undefined) {
  const end = deletesAt ? new Date(deletesAt) : new Date(Date.now() + 30 * DAY)
  const days = Math.max(1, Math.ceil((end.getTime() - Date.now()) / DAY))
  const date = end.toLocaleDateString('pt-BR', { day: '2-digit', month: '2-digit' })
  return {
    title: `Sua conta será excluída em ${days} ${days === 1 ? 'dia' : 'dias'}`,
    description: `Você pediu para excluir sua conta. Seu plano e seu histórico continuam guardados até ${date}; depois disso, são apagados de vez.`,
  }
}

export function useAuthModal() {
  const route = useRoute()
  const router = useRouter()
  const auth = useAuth()
  const { busy, error, notice, run, reset } = useAction()

  const view = computed(() => views.find(v => v === route.query.auth) ?? null)
  const token = computed(() => String(route.query.token ?? ''))
  const saving = computed(() => route.query.intent === 'save')
  const form = reactive({ name: '', email: '', password: '', accepted: false })
  const sentTo = ref('')
  const cooldown = ref(0)
  const confirmed = ref(false)

  // O aceite e a conta arquivada não fecham: só saem escolhendo ou saindo da conta.
  const locked = computed(() => (view.value === 'consent' && !!auth.me.value?.consentRequired)
    || (view.value === 'restore' && !!auth.me.value?.deletesAt))
  const heading = computed(() => {
    if (!view.value) return { title: '', description: '' }
    if (view.value === 'signup' && saving.value)
      return { title: 'Salve seu plano', description: 'Crie sua conta para guardar o plano e voltar a ele quando quiser.' }
    if (view.value === 'forgot' && sentTo.value)
      return { title: 'Confira seu e-mail', description: `Se existir uma conta com ${sentTo.value}, enviamos um link para criar a nova senha. Veja também o spam.` }
    if (view.value === 'confirm' && !busy.value && (confirmed.value || error.value))
      return { title: 'Confirmar e-mail', description: confirmed.value ? 'Tudo certo com a sua conta.' : 'Não deu para confirmar com este link.' }
    if (view.value === 'restore') return restoreHeading(auth.me.value?.deletesAt)
    return copy[view.value]
  })

  function open(next: AuthView) {
    reset()
    sentTo.value = ''
    router.replace({ query: { ...route.query, auth: next, token: undefined, error: undefined } })
  }

  function close() {
    if (locked.value) return
    router.replace({ query: { ...route.query, auth: undefined, token: undefined, error: undefined, intent: undefined } })
  }

  function startCooldown() {
    cooldown.value = RESEND_SECONDS
    const timer = setInterval(() => {
      cooldown.value -= 1
      if (cooldown.value <= 0) clearInterval(timer)
    }, 1000)
  }

  function sendForgot() {
    return run(() => auth.forgot(form.email), () => {
      sentTo.value = form.email
      startCooldown()
    })
  }

  function submit() {
    switch (view.value) {
      case 'login': return run(() => auth.login(form.email, form.password), () => auth.me.value?.deletesAt ? open('restore') : close())
      case 'signup': return run(() => auth.register(form.name, form.email, form.password, form.accepted), close)
      case 'forgot': return sendForgot()
      case 'reset':
        return run(() => auth.reset(token.value, form.password), () => {
          router.replace({ query: { ...route.query, auth: 'login', token: undefined } })
          notice.value = 'Senha criada. Agora é só entrar.'
        })
      case 'consent': return run(() => auth.acceptConsents(), close)
      // Recarrega a página: o que ela tentou ler enquanto a conta estava arquivada voltou 403.
      case 'restore': return run(() => auth.restore(), () => window.location.assign(route.path))
    }
  }

  function resendConfirmation() {
    return run(() => auth.resend(), 'Enviamos um novo link para o seu e-mail.')
  }

  async function leave() {
    await auth.logout()
    router.replace({ query: { ...route.query, auth: undefined, intent: undefined } })
  }

  watch(() => route.query.error, (value) => {
    if (value === 'google') error.value = 'Não foi possível entrar com o Google. Tente de novo ou use e-mail e senha.'
  }, { immediate: true })

  watch([view, token], ([current, value]) => {
    if (current !== 'confirm' || !value || import.meta.server) return
    confirmed.value = false
    run(() => auth.confirm(value), () => { confirmed.value = true })
  }, { immediate: true })

  watch(() => auth.me.value?.deletesAt, (deletesAt) => {
    if (deletesAt && view.value !== 'restore' && import.meta.client) open('restore')
  }, { immediate: true })

  watch(() => auth.me.value?.consentRequired, (required) => {
    if (required && !auth.me.value?.deletesAt && view.value !== 'consent' && import.meta.client) open('consent')
  }, { immediate: true })

  return {
    view, heading, form, busy, error, notice, sentTo, cooldown, confirmed, locked, saving, me: auth.me, google: auth.google,
    open, close, submit, sendForgot, resendConfirmation, leave,
  }
}
