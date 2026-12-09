import type { AuditEntry } from '~/types/gradua'

export async function useAdminAudit() {
  const admin = useAdmin()
  const page = ref(0)
  const { data } = await useAsyncData('admin:audit', () => admin.audit(page.value), { watch: [page] })
  const details = (entry: AuditEntry) =>
    entry.details ? Object.entries(entry.details).map(([k, v]) => `${k}: ${v}`).join(' · ') : ''
  return { page, data, details }
}
