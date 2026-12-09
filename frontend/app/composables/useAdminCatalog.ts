export async function useAdminCatalog() {
  const admin = useAdmin()
  const { data } = await useAsyncData('admin:catalog', () => admin.catalog())
  const onlyRemoved = ref(false)
  const courses = computed(() => (data.value?.courses ?? [])
    .filter(c => !onlyRemoved.value || c.removedAt || c.curricula.some(cu => cu.removedAt)))
  return { data, onlyRemoved, courses }
}
