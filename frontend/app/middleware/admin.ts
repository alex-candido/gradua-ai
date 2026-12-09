export default defineNuxtRouteMiddleware((to) => {
  const { me, isAdmin, isSuperuser } = useAuth()
  if (!me.value) return navigateTo({ path: '/', query: { auth: 'login' } })
  if (!isAdmin.value || (to.meta.superuser && !isSuperuser.value)) return navigateTo('/')
})
