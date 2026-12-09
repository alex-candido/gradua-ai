import type { CurriculumDetail, PlanOptionsQuery, PlanView, StudentQuery, TranscriptCheck } from '~/types/gradua'

export function useCurricula() {
  function fetchCurriculum(course: string, curriculum?: string) {
    return $fetch<CurriculumDetail>(`/api/v1/courses/${course}`, { query: { curriculum } })
  }

  function fetchCheck(course: string, curriculum: string | undefined, student: StudentQuery) {
    return $fetch<TranscriptCheck>(`/api/v1/courses/${course}/check`, { query: { curriculum, ...student } })
  }

  function fetchPlan(course: string, curriculum: string | undefined, student: StudentQuery, options: PlanOptionsQuery) {
    return $fetch<PlanView>(`/api/v1/courses/${course}/plan`, { query: { curriculum, ...student, ...options } })
  }

  return { fetchCurriculum, fetchCheck, fetchPlan }
}
