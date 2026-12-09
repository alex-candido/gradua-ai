import type { InstitutionDetail } from '~/types/gradua'

export interface CourseFilters { q: string, campus: string, shift: string, degree: string }

export function useCourseSearch(detail: Ref<InstitutionDetail | null | undefined>) {
  const route = useRoute()
  const router = useRouter()

  const filters = computed<CourseFilters>(() => ({
    q: str(route.query.q),
    campus: str(route.query.campus),
    shift: str(route.query.shift),
    degree: str(route.query.degree),
  }))
  const filtered = computed(() => Object.values(filters.value).some(Boolean))

  const campuses = computed(() => detail.value?.campuses ?? [])
  const allCourses = computed(() => campuses.value.flatMap(c => c.courses))
  const options = computed(() => ({
    campuses: campuses.value.map(c => ({ value: c.slug, label: c.name.replace(/^Campus d[aeo]s? /, '') })),
    shifts: unique(allCourses.value.map(c => [c.shift, c.shiftLabel])),
    degrees: unique(allCourses.value.map(c => [c.degree, c.degreeLabel])),
  }))

  const groups = computed(() => {
    const { q, campus, shift, degree } = filters.value
    return campuses.value
      .filter(c => !campus || c.slug === campus)
      .map(c => ({ ...c, courses: c.courses.filter(course =>
        (!q || plain(course.name).includes(plain(q.trim())))
        && (!shift || course.shift === shift)
        && (!degree || course.degree === degree)) }))
      .filter(c => c.courses.length)
  })

  function update(patch: Partial<CourseFilters>) {
    const next = { ...route.query } as Record<string, string | undefined>
    for (const [k, v] of Object.entries(patch)) next[k] = v || undefined
    router.replace({ query: next })
  }

  const clear = () => router.replace({ query: {} })

  return { filters, filtered, options, allCourses, groups, update, clear }
}

const str = (v: unknown) => (typeof v === 'string' ? v : '')
const unique = (pairs: string[][]) => [...new Map(pairs.map(([v, l]) => [v!, l!])).entries()]
  .filter(([v]) => v).map(([value, label]) => ({ value, label }))
