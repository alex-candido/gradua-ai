export default defineNuxtRouteMiddleware(() => {
  if (!useRuntimeConfig().public.uiCatalog) throw createError({ statusCode: 404, statusMessage: 'Página não encontrada' })
})
