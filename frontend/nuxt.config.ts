import tailwindcss from '@tailwindcss/vite'
import { fileURLToPath } from 'node:url'
import type { Plugin } from 'vite'

const mainCss = fileURLToPath(new URL('./app/assets/css/main.css', import.meta.url))
const tailwindReference: Plugin = {
  name: 'gradua:tailwind-reference',
  enforce: 'pre',
  transform(code, id) {
    if (!/\.vue\?.*type=style/.test(id) || !code.includes('@apply') || code.includes('@reference')) return
    return { code: `@reference "${mainCss}";\n${code}`, map: null }
  },
}

export default defineNuxtConfig({
  modules: ['shadcn-nuxt', '@pinia/nuxt'],
  shadcn: { prefix: '', componentDir: '@/components/ui' },
  runtimeConfig: {
    public: {
      uiCatalog: process.env.GRADUA_UI_CATALOG === 'true' || process.env.NUXT_PUBLIC_UI_CATALOG === 'true',
      mock: process.env.GRADUA_MOCK === 'true' || process.env.NUXT_PUBLIC_MOCK === 'true',
    },
  },
  compatibilityDate: '2026-11-01',
  devtools: { enabled: false },
  css: ['~/assets/css/main.css'],
  imports: { dirs: ['composables/api'] },
  components: [
    { path: '~/components/domain', pathPrefix: false },
    { path: '~/components', ignore: ['ui/**', 'domain/**'] },
  ],
  build: { transpile: ['@lucide/vue'] },
  typescript: { tsConfig: { vueCompilerOptions: { plugins: ['@vue/language-plugin-pug'] } } },
  vite: { plugins: [tailwindReference, tailwindcss()] },
  routeRules: {
    '/institutional': { redirect: '/institutional/about' },
    '/transparency': { redirect: '/transparency/data' },
    '/app/**': { ssr: false },
  },
  app: {
    head: {
      htmlAttrs: { lang: 'pt-BR' },
      title: 'Gradua Aí · Planejador de Curso',
      meta: [
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: 'Quanto falta, o que dá para cursar agora e um plano até a formatura.' },
        { name: 'theme-color', content: '#0f4c5c' },
      ],
      link: [
        { rel: 'icon', type: 'image/svg+xml', href: '/favicon.svg' },
        { rel: 'preconnect', href: 'https://fonts.googleapis.com' },
        { rel: 'preconnect', href: 'https://fonts.gstatic.com', crossorigin: '' },
        {
          rel: 'stylesheet',
          href: 'https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Space+Grotesk:wght@500;700&display=swap',
        },
      ],
    },
  },
})
