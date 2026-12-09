import type { CurriculumDetail, PlanOptionsQuery, PlanView, StudentQuery, TranscriptCheck } from '~/types/gradua'

export function useCurricula() {
  function fetchCurriculum(slug: string) {
    return $fetch<CurriculumDetail>(`/api/curricula/${slug}`)
  }

  function fetchCheck(slug: string, student: StudentQuery) {
    return $fetch<TranscriptCheck>(`/api/curricula/${slug}/check`, { query: student })
  }

  function fetchPlan(slug: string, student: StudentQuery, options: PlanOptionsQuery) {
    return $fetch<PlanView>(`/api/curricula/${slug}/plan`, { query: { ...student, ...options } })
  }

  return { fetchCurriculum, fetchCheck, fetchPlan }
}
