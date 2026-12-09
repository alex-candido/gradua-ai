import type { H3Event } from 'h3'

export function proxyToApi(event: H3Event) {
  const apiUrl = process.env.BACKEND_INTERNAL_URL ?? process.env.GRADUA_API_URL ?? 'http://api:8080'
  return proxyRequest(event, new URL(event.path, apiUrl).href)
}
