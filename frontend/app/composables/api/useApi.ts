function xsrfToken() {
  if (import.meta.server) return undefined
  return document.cookie.split('; ').find(c => c.startsWith('XSRF-TOKEN='))?.split('=')[1]
}

// o Spring devolve o token do CSRF num cookie; as chamadas que mudam algo o mandam de volta no header
export function useApi() {
  const requestFetch = useRequestFetch()
  return requestFetch.create({
    async onRequest({ options }) {
      const method = (options.method ?? 'GET').toUpperCase()
      if (method === 'GET') return
      if (!xsrfToken()) await $fetch('/api/v1/public/auth/providers')
      const token = xsrfToken()
      if (token) options.headers.set('X-XSRF-TOKEN', decodeURIComponent(token))
    },
  })
}
