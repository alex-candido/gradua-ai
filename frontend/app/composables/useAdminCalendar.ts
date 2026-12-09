import type { AcademicTerm } from '~/types/gradua'

export async function useAdminCalendar() {
  const admin = useAdmin()
  const { me } = useAuth()
  const { error, run } = useAction()
  const { fetchInstitutions } = useInstitutions()
  const canManage = computed(() => !!me.value?.authorities.includes('calendar:manage'))

  // o contexto do Nuxt some depois do primeiro await: as duas buscas começam juntas
  const institution = useState('admin:calendar:institution', () => '')
  const institutionsRequest = useAsyncData('admin:institutions', () => fetchInstitutions())
  const termsRequest = useAsyncData('admin:terms', async () => {
    if (!institution.value) institution.value = (await fetchInstitutions())[0]?.slug ?? ''
    return institution.value ? admin.terms(institution.value) : [] as AcademicTerm[]
  }, { watch: [institution] })
  const [{ data: institutions }, { data: terms, refresh }] = await Promise.all([institutionsRequest, termsRequest])
  const form = reactive({ code: '', startsOn: '', endsOn: '' })

  const create = () => run(async () => {
    await admin.createTerm({ institution: institution.value, ...form })
    Object.assign(form, { code: '', startsOn: '', endsOn: '' })
    await refresh()
  })
  const save = (term: AcademicTerm) => run(async () => {
    await admin.updateTerm(term.id, term.startsOn, term.endsOn)
    await refresh()
  })
  const remove = (term: AcademicTerm) => run(async () => {
    await admin.deleteTerm(term.id)
    await refresh()
  })

  return { institutions, institution, terms, form, canManage, error, create, save, remove }
}
