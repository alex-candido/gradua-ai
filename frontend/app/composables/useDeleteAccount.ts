export const DELETE_WORD = 'EXCLUIR'
export const EXPORT_URL = '/api/v1/me/export'

// Configurações → Conta: baixar os dados e excluir a conta (senha, ou "EXCLUIR" para quem só entra pelo Google).
export function useDeleteAccount() {
  const api = useApi()
  const { me } = useAuth()
  const { busy, error, run, reset } = useAction()
  const open = ref(false)
  watch(open, reset)
  const usesPassword = computed(() => !!me.value?.hasPassword)

  const remove = (value: string) => run(async () => {
    await api('/api/v1/me', { method: 'DELETE', body: usesPassword.value ? { password: value } : { confirmation: value.trim().toUpperCase() } })
    // Recarrega do zero: a sessão acabou e nada da conta pode ficar na memória da página.
    window.location.assign('/')
  })

  return { open, usesPassword, busy, error, remove }
}
