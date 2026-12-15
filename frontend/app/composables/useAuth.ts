import type { Me } from '~/types/gradua'

export function useAuth() {
  const api = useApi()
  const me = useState<Me | null>('auth.me', () => null)
  const loaded = useState('auth.loaded', () => false)
  const google = useState('auth.google', () => false)

  const isAdmin = computed(() => !!me.value?.roles.some(r => r === 'ROLE_ADMIN' || r === 'ROLE_SUPERUSER'))
  const isSuperuser = computed(() => !!me.value?.roles.includes('ROLE_SUPERUSER'))

  async function load() {
    const [session, providers] = await Promise.all([
      api<Me>('/api/v1/me').catch(() => null),
      api<{ google: boolean }>('/api/v1/public/auth/providers').catch(() => ({ google: false })),
    ])
    me.value = session
    google.value = providers.google
    loaded.value = true
  }

  async function login(email: string, password: string) {
    me.value = await api<Me>('/api/v1/public/auth/login', { method: 'POST', body: { email, password } })
  }

  async function register(name: string, email: string, password: string, acceptedTerms: boolean) {
    me.value = await api<Me>('/api/v1/public/auth/register', { method: 'POST', body: { name, email, password, acceptedTerms } })
  }

  async function acceptConsents() {
    me.value = await api<Me>('/api/v1/me/consents', { method: 'POST' })
  }

  async function restore() {
    await api('/api/v1/me/restore', { method: 'POST' })
    me.value = await api<Me>('/api/v1/me')
  }

  async function logout() {
    await api('/api/v1/auth/logout', { method: 'POST' })
    me.value = null
  }

  const forgot = (email: string) => api('/api/v1/public/auth/password/forgot', { method: 'POST', body: { email } })
  const reset = (token: string, newPassword: string) =>
    api('/api/v1/public/auth/password/reset', { method: 'POST', body: { token, newPassword } })
  async function updateName(name: string) {
    me.value = await api<Me>('/api/v1/me', { method: 'PATCH', body: { name } })
  }

  const changePassword = (currentPassword: string, newPassword: string) =>
    api('/api/v1/me/password', { method: 'PUT', body: { currentPassword, newPassword } })
  const resend = () => api('/api/v1/me/email/resend', { method: 'POST' })

  async function confirm(token: string) {
    await api('/api/v1/public/auth/email/confirm', { method: 'POST', body: { token } })
    if (me.value) me.value = { ...me.value, emailVerified: true }
  }

  return { me, loaded, google, isAdmin, isSuperuser, load, login, register, acceptConsents, restore, logout, forgot, reset, resend, confirm, updateName, changePassword }
}

export function errorMessage(error: unknown, fallback = 'Não deu certo. Tente de novo.') {
  const data = (error as { data?: { detail?: string, errors?: Record<string, string> } })?.data
  return Object.values(data?.errors ?? {})[0] ?? data?.detail ?? fallback
}
