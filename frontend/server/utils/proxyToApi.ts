import type { H3Event } from 'h3'

export function proxyToApi(event: H3Event) {
  const apiUrl = process.env.BACKEND_INTERNAL_URL ?? process.env.GRADUA_API_URL ?? 'http://api:8080'
  // Repassa o IP do navegador: a API grava o IP no aceite dos termos.
  const ip = getRequestIP(event, { xForwardedFor: true })
  return proxyRequest(event, new URL(event.path, apiUrl).href, { headers: ip ? { 'x-forwarded-for': ip } : {} })
}
