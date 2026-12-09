import type {
  AcademicTerm, AdminCatalog, AdminDashboard, AdminUser, AuditEntry, DataImport, Page,
} from '~/types/gradua'

export function useAdmin() {
  const api = useApi()
  return {
    dashboard: () => api<AdminDashboard>('/api/v1/admin/dashboard'),
    users: (q: string, page: number) => api<Page<AdminUser>>('/api/v1/admin/users', { query: { q, page } }),
    setAdmin: (id: string, admin: boolean) =>
      api<AdminUser>(`/api/v1/admin/users/${id}/roles`, { method: 'PUT', body: { admin } }),
    setEnabled: (id: string, enabled: boolean) =>
      api<AdminUser>(`/api/v1/admin/users/${id}`, { method: 'PATCH', body: { enabled } }),
    imports: () => api<DataImport[]>('/api/v1/admin/imports'),
    importVersion: (version: string) => api<DataImport>('/api/v1/admin/imports', { method: 'POST', body: { version } }),
    catalog: () => api<AdminCatalog>('/api/v1/admin/catalog'),
    terms: (institution: string) => api<AcademicTerm[]>('/api/v1/admin/calendar', { query: { institution } }),
    createTerm: (body: Omit<AcademicTerm, 'id'>) =>
      api<AcademicTerm>('/api/v1/admin/calendar', { method: 'POST', body }),
    updateTerm: (id: number, startsOn: string, endsOn: string) =>
      api<AcademicTerm>(`/api/v1/admin/calendar/${id}`, { method: 'PUT', body: { startsOn, endsOn } }),
    deleteTerm: (id: number) => api(`/api/v1/admin/calendar/${id}`, { method: 'DELETE' }),
    audit: (page: number) => api<Page<AuditEntry>>('/api/v1/admin/audit', { query: { page } }),
  }
}

export const formatDate = (value: string | null) =>
  value ? new Date(value).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' }) : '—'
