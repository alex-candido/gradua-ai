export default defineNuxtRouteMiddleware(() => {
  const { me } = useAuth()
  if (!me.value) return navigateTo({ path: '/', query: { auth: 'login' } })
})
