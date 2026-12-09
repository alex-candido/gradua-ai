export async function useAdminDashboard() {
  const admin = useAdmin()
  const { data } = await useAsyncData('admin:dashboard', () => admin.dashboard())
  return { data }
}
