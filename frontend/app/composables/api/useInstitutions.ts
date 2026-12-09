import type { InstitutionDetail, InstitutionSummary } from '~/types/gradua'

export function useInstitutions() {
  function fetchInstitutions() {
    return $fetch<InstitutionSummary[]>('/api/v1/institutions')
  }

  function fetchInstitution(slug: string) {
    return $fetch<InstitutionDetail>(`/api/v1/institutions/${slug}`)
  }

  return { fetchInstitutions, fetchInstitution }
}
