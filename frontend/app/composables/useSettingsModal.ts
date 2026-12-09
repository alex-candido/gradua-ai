export type SettingsTab = 'account' | 'security'
export const settingsTabs: { id: SettingsTab, label: string }[] = [
  { id: 'account', label: 'Conta' }, { id: 'security', label: 'Segurança' },
]

export function useSettingsModal() {
  const route = useRoute()
  const router = useRouter()
  const auth = useAuth()
  const { busy, error, notice, run, reset } = useAction()

  const tab = computed(() => (auth.me.value ? settingsTabs.find(t => t.id === route.query.settings)?.id : undefined) ?? null)
  const name = ref('')
  const password = reactive({ current: '', next: '' })
  const hasGoogle = computed(() => !!auth.me.value?.loginMethods.includes('GOOGLE'))
  const nameChanged = computed(() => name.value.trim() !== auth.me.value?.name)

  watch(tab, () => {
    name.value = auth.me.value?.name ?? ''
    Object.assign(password, { current: '', next: '' })
    reset()
  }, { immediate: true })

  function go(next?: SettingsTab) {
    router.replace({ query: { ...route.query, settings: next } })
  }

  const saveName = () => run(() => auth.updateName(name.value), 'Nome atualizado.')
  const savePassword = () => run(async () => {
    await auth.changePassword(password.current, password.next)
    Object.assign(password, { current: '', next: '' })
  }, 'Senha trocada.')

  return { me: auth.me, tab, name, password, hasGoogle, nameChanged, busy, error, notice, go, saveName, savePassword }
}
