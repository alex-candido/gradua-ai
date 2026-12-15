export function useAppTabs() {
  const route = useRoute()
  const store = usePlanStore()
  // Num cenário, as abas levam ao plano principal: a semana é do curso, não do cenário (spec C1, seção 8).
  return computed(() => {
    const id = typeof route.params.id === 'string' ? route.params.id : undefined
    const main = store.detail?.id === id && store.detail?.kind === 'scenario' ? store.detail.mainId : id
    return appTabs(main)
  })
}
