export function useAppTabs() {
  const route = useRoute()
  return computed(() => appTabs(typeof route.params.id === 'string' ? route.params.id : undefined))
}
