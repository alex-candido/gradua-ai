export const importStatusLabels = { PROCESSING: 'processando', COMPLETED: 'concluída', FAILED: 'falhou' } as const

export async function useAdminImports() {
  const admin = useAdmin()
  const { me } = useAuth()
  const { busy, error, run } = useAction()
  const version = ref('')
  const canImport = computed(() => !!me.value?.authorities.includes('catalog:import'))
  const { data, refresh } = await useAsyncData('admin:imports', () => admin.imports())

  const start = () => run(async () => {
    await admin.importVersion(version.value.trim())
    version.value = ''
    await refresh()
  })

  return { data, version, canImport, busy, error, start }
}
