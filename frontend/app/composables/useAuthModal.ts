export type AuthView = 'login' | 'signup' | 'forgot' | 'reset' | 'confirm'

const views: AuthView[] = ['login', 'signup', 'forgot', 'reset', 'confirm']
export const authTitles: Record<AuthView, string> = {
  login: 'Entrar', signup: 'Criar conta', forgot: 'Esqueci a senha', reset: 'Nova senha', confirm: 'Confirmar e-mail',
}

export function useAuthModal() {
  const route = useRoute()
  const router = useRouter()
  const auth = useAuth()
  const { busy, error, notice, run, reset } = useAction()

  const view = computed(() => views.find(v => v === route.query.auth) ?? null)
  const token = computed(() => String(route.query.token ?? ''))
  const form = reactive({ name: '', email: '', password: '' })

  function open(next: AuthView) {
    reset()
    router.replace({ query: { ...route.query, auth: next, token: undefined, error: undefined } })
  }

  function close() {
    router.replace({ query: { ...route.query, auth: undefined, token: undefined, error: undefined } })
  }

  function submit() {
    switch (view.value) {
      case 'login': return run(() => auth.login(form.email, form.password), close)
      case 'signup': return run(() => auth.register(form.name, form.email, form.password), close)
      case 'forgot':
        return run(() => auth.forgot(form.email), 'Se existir uma conta com este e-mail, enviamos um link para criar a nova senha.')
      case 'reset':
        return run(() => auth.reset(token.value, form.password), () => {
          router.replace({ query: { ...route.query, auth: 'login', token: undefined } })
          notice.value = 'Senha criada. Agora é só entrar.'
        })
    }
  }

  watch(() => route.query.error, (value) => {
    if (value === 'google') error.value = 'Não foi possível entrar com o Google.'
  }, { immediate: true })

  watch([view, token], ([current, value]) => {
    if (current !== 'confirm' || !value || import.meta.server) return
    run(() => auth.confirm(value), 'E-mail confirmado. Obrigado!')
  }, { immediate: true })

  return { view, form, busy, error, notice, google: auth.google, open, close, submit }
}
