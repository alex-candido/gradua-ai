export default defineNuxtPlugin(async () => {
  const { loaded, load } = useAuth()
  if (!loaded.value) await load()
})
