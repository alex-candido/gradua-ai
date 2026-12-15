import type { PlanDetail } from '~/types/gradua'
import type { StartDraft } from '~/composables/useStartWizard'

export interface SavedPlan { id: string, course: string, curriculum: string, created: boolean }

// O rascunho mora na API desde a escolha do curso; o id vem sempre de lá.
export function useDrafts() {
  const api = useApi()

  const answers = (d: StartDraft) => ({
    course: d.course,
    curriculum: d.curriculum || undefined,
    entry: d.entry || undefined,
    history: { done: d.done, activityHours: d.activityHours },
    preferences: { track: d.track || null, maxHours: Number(d.maxHours) || null, maxCourses: Number(d.maxCourses) || null },
  })

  const create = (course: string, curriculum: string) =>
    api<PlanDetail>('/api/v1/public/drafts', { method: 'POST', body: { course, curriculum: curriculum || undefined } })
  const get = (id: string) => api<PlanDetail>(`/api/v1/public/drafts/${id}`)
  const update = (id: string, d: StartDraft) => api<PlanDetail>(`/api/v1/public/drafts/${id}`, { method: 'PATCH', body: answers(d) })
  const save = (id: string, replace = false) =>
    api<SavedPlan>(`/api/v1/me/drafts/${id}/save`, { method: 'POST', query: replace ? { replace: true } : undefined })

  // Rascunho completo de uma vez (o plano que ficou no navegador).
  async function createWith(d: StartDraft) {
    const { id } = await create(d.course, d.curriculum)
    await update(id, d)
    return id
  }

  return { create, get, update, save, createWith }
}
