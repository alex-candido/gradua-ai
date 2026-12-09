export function useAdminNav() {
  const { isSuperuser } = useAuth()
  const links = computed(() => [
    { to: '/admin', label: 'Painel' },
    { to: '/admin/users', label: 'Usuários' },
    { to: '/admin/imports', label: 'Importações' },
    { to: '/admin/catalog', label: 'Catálogo' },
    { to: '/admin/calendar', label: 'Calendário' },
    ...(isSuperuser.value ? [{ to: '/admin/audit', label: 'Auditoria' }] : []),
  ])
  return { links }
}
