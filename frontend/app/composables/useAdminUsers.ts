import { refDebounced } from '@vueuse/core'
import type { AdminUser } from '~/types/gradua'

export const roleLabels: Record<string, string> = { ROLE_STUDENT: 'aluno', ROLE_ADMIN: 'admin', ROLE_SUPERUSER: 'superuser' }

export async function useAdminUsers() {
  const admin = useAdmin()
  const { isSuperuser } = useAuth()
  const { error, run } = useAction()
  const q = ref('')
  const search = refDebounced(q, 300)
  const page = ref(0)
  watch(search, () => { page.value = 0 })

  const { data, refresh } = await useAsyncData('admin:users', () => admin.users(search.value, page.value),
    { watch: [search, page] })

  const isAdmin = (user: AdminUser) => user.roles.includes('ROLE_ADMIN')
  const canManage = (user: AdminUser) => isSuperuser.value && !user.roles.includes('ROLE_SUPERUSER')
  const roles = (user: AdminUser) => user.roles.map(r => roleLabels[r] ?? r).join(', ')
  const toggleAdmin = (user: AdminUser) => run(async () => {
    await admin.setAdmin(user.publicId, !isAdmin(user))
    await refresh()
  })
  const toggleEnabled = (user: AdminUser) => run(async () => {
    await admin.setEnabled(user.publicId, !user.enabled)
    await refresh()
  })

  return { q, page, data, error, isSuperuser, isAdmin, canManage, roles, toggleAdmin, toggleEnabled }
}
