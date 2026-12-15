// /app sem id: abre o último curso, oferece o plano do navegador ou leva ao passo a passo.
export function useAppEntry() {
  const store = usePlanStore()
  const offer = ref(false)
  const failed = ref(false)
  const importing = ref(false)
  const importFailed = ref(false)

  async function route() {
    failed.value = false
    try {
      const id = await store.entry()
      if (id) return navigateTo(`/app/${id}`, { replace: true })
      if (store.hasBrowserPlan) offer.value = true
      else return navigateTo('/app/new', { replace: true })
    }
    catch {
      failed.value = true
    }
  }
  onMounted(route)

  async function importPlan() {
    importing.value = true
    importFailed.value = false
    try {
      const id = await store.importBrowserPlan()
      if (id) await navigateTo(`/app/${id}`, { replace: true })
    }
    catch {
      importFailed.value = true
    }
    finally {
      importing.value = false
    }
  }

  function startFresh() {
    store.dismissBrowserPlan()
    return navigateTo('/app/new')
  }

  return { offer, failed, importing, importFailed, importPlan, startFresh, retry: route }
}
