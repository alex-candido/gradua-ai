import { useWindowScroll } from '@vueuse/core'

export function useSiteHeader() {
  const route = useRoute()
  const { me, isAdmin, logout } = useAuth()
  const { y } = useWindowScroll()
  const scrolled = computed(() => y.value > 8)
  const open = ref(false)

  const links = [
    { label: 'Universidades', to: { path: '/', hash: '#universidades' } },
    { label: 'Como funciona', to: { path: '/', hash: '#como-funciona' } },
    { label: 'Sobre', to: '/institutional/about' },
  ]
  const loginTo = computed(() => ({ query: { ...route.query, auth: 'login' } }))
  const settingsTo = computed(() => ({ query: { ...route.query, settings: 'account' } }))
  const firstName = computed(() => me.value?.name.split(' ')[0] ?? '')
  const initials = computed(() => (me.value?.name ?? '').split(' ').filter(Boolean).slice(0, 2).map(p => p[0]).join('').toUpperCase())

  watch(() => route.fullPath, () => { open.value = false })

  async function leave() {
    open.value = false
    await logout()
    if (route.path.startsWith('/admin')) await navigateTo('/')
  }

  return { me, isAdmin, scrolled, open, links, loginTo, settingsTo, firstName, initials, leave }
}
