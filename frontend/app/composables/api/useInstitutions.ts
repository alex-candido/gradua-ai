import type { InstitutionDetail, InstitutionSummary } from '~/types/gradua'
import { mockInstitutions } from '~/mocks/institutions'

export function useInstitutions() {
  const { mock } = useRuntimeConfig().public

  function fetchInstitutions() {
    if (mock) return Promise.resolve(mockInstitutions)
    return $fetch<InstitutionSummary[]>('/api/v1/institutions')
  }

  function fetchInstitution(slug: string) {
    return $fetch<InstitutionDetail>(`/api/v1/institutions/${slug}`)
  }

  return { fetchInstitutions, fetchInstitution }
}
