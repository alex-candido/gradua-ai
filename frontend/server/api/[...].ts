export default defineEventHandler((event) => {
  const apiUrl = process.env.BACKEND_INTERNAL_URL ?? process.env.GRADUA_API_URL ?? 'http://api:8080'
  return proxyRequest(event, new URL(event.path, apiUrl).href)
})
