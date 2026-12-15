import type { CatalogVersion } from '~/types/gradua'

export type CourseGrouping = 'campus' | 'az'

export async function useUniversityPage() {
  const slug = useRoute().params.slug as string
  const { fetchInstitution } = useInstitutions()
  const event = useRequestEvent()
  const request = useAsyncData(`university:${slug}`, () => fetchInstitution(slug))
  const { data: detail, status, error, refresh } = request
  const { data: catalog } = useLazyAsyncData('public-catalog', () => $fetch<CatalogVersion>('/api/v1/public/catalog').catch(() => null))
  const notFound = computed(() => error.value?.statusCode === 404)

  const institution = computed(() => detail.value?.institution ?? null)
  const choices = useCourseChoices(computed(() => detail.value ?? null))
  const grouping = ref<CourseGrouping>('campus')

  const groups = computed(() => [...choices.groups.value].sort((a, b) => b.courses.length - a.courses.length))
  const courses = computed(() => groups.value.flatMap(g => g.courses))
  const alphabetical = computed(() => [...courses.value].sort((a, b) => a.shortName.localeCompare(b.shortName, 'pt-BR')))
  const allCourses = computed(() => (detail.value?.campuses ?? []).flatMap(c => c.courses))
  const campusCount = computed(() => detail.value?.campuses.length ?? 0)
  const stats = computed(() => [
    { value: allCourses.value.length, label: 'cursos' },
    { value: campusCount.value, label: campusCount.value === 1 ? 'campus' : 'campi' },
    { value: allCourses.value.filter(c => c.shift === 'evening').length, label: 'cursos à noite' },
  ])
  const filtering = computed(() => !!choices.query.value.trim() || [choices.campus, choices.degree, choices.shift].some(f => f.value !== 'all'))
  const activeFilters = computed(() => [choices.campus, choices.degree, choices.shift].filter(f => f.value !== 'all').length)

  function clear() {
    choices.query.value = ''
    choices.campus.value = 'all'
    choices.degree.value = 'all'
    choices.shift.value = 'all'
  }

  const courseLink = (courseSlug: string) => `/institutions/${slug}/courses/${courseSlug}`
  const updatedAt = computed(() => catalog.value?.importedAt
    ? new Date(catalog.value.importedAt).toLocaleDateString('pt-BR', { day: 'numeric', month: 'long', year: 'numeric', timeZone: 'America/Sao_Paulo' })
    : null)

  await request
  if (notFound.value && event) setResponseStatus(event, 404)

  return {
    slug, institution, status, notFound, failed: computed(() => !!error.value && !notFound.value), refresh,
    ...choices, groups, grouping, alphabetical, allCourses, campusCount, stats, filtering, activeFilters, clear, courseLink, catalog, updatedAt,
  }
}
