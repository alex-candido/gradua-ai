<script setup lang="ts">
import { ArrowRight, LogOut, Menu, Settings, Shield, X } from '@lucide/vue'

const { me, isAdmin, scrolled, open, links, loginTo, settingsTo, firstName, initials, leave } = useSiteHeader()
</script>

<template lang="pug">
header.gradua-site-header
  .site-header-wrap
    .site-header-pill(:class="{ 'is-scrolled': scrolled || open }")
      NuxtLink.site-header-home(to="/" aria-label="Gradua Aí, página inicial")
        SiteLogo
      nav.site-header-nav(aria-label="Principal")
        NuxtLink.site-header-link(v-for="l in links" :key="l.label" :to="l.to") {{ l.label }}
      .site-header-actions
        template(v-if="!me")
          Button.site-header-desktop(variant="ghost" size="sm" as-child)
            NuxtLink(:to="loginTo") Entrar
          Button.site-header-desktop(size="sm" as-child)
            NuxtLink(to="/app/start") Começar meu plano
        DropdownMenu(v-else)
          DropdownMenuTrigger(as-child)
            button.site-header-account(type="button")
              Avatar.size-8
                AvatarFallback.site-header-avatar {{ initials }}
              span.site-header-name {{ firstName }}
          ClientOnly
            DropdownMenuContent.w-52(align="end")
              DropdownMenuLabel.truncate {{ me.email }}
              DropdownMenuSeparator
              DropdownMenuItem(as-child)
                NuxtLink(to="/app")
                  ArrowRight
                  | Meu curso
              DropdownMenuItem(as-child)
                NuxtLink(:to="settingsTo")
                  Settings
                  | Configurações
              DropdownMenuItem(v-if="isAdmin" as-child)
                NuxtLink(to="/admin")
                  Shield
                  | Admin
              DropdownMenuSeparator
              DropdownMenuItem(@select="leave")
                LogOut
                | Sair
        Button.site-header-toggle(
          variant="ghost" size="icon" :aria-expanded="open" aria-controls="site-header-mobile"
          :aria-label="open ? 'Fechar menu' : 'Abrir menu'" @click="open = !open")
          X(v-if="open")
          Menu(v-else)

    Transition(name="site-header-drop")
      .site-header-mobile#site-header-mobile(v-if="open")
        NuxtLink.site-header-mobile-link(v-for="l in links" :key="l.label" :to="l.to") {{ l.label }}
        .site-header-mobile-actions(v-if="!me")
          Button(variant="outline" as-child)
            NuxtLink(:to="loginTo") Entrar
          Button(as-child)
            NuxtLink(to="/app/start") Começar meu plano
</template>

<style>
.gradua-site-header {
  @apply sticky top-0 z-40 px-3 pt-3;
  .site-header-wrap { @apply relative mx-auto max-w-5xl; }
  .site-header-pill {
    @apply flex h-14 items-center justify-between gap-4 rounded-full border border-transparent px-3 pl-5 transition duration-300;
    &.is-scrolled { @apply border-border bg-card/80 shadow-lg shadow-primary/5 backdrop-blur-md; }
  }
  .site-header-home { @apply shrink-0; }
  .site-header-nav { @apply hidden items-center gap-1 md:flex; }
  .site-header-link {
    @apply rounded-full px-3.5 py-1.5 text-sm font-medium text-muted-foreground transition hover:bg-accent hover:text-foreground;
  }
  .site-header-actions { @apply flex items-center gap-1.5; }
  .site-header-desktop { @apply hidden rounded-full md:inline-flex; }
  .site-header-account { @apply flex items-center gap-2 rounded-full py-1 pr-3 pl-1 text-sm font-medium transition hover:bg-accent; }
  .site-header-avatar { @apply bg-primary text-xs font-semibold text-primary-foreground; }
  .site-header-name { @apply hidden sm:inline; }
  .site-header-toggle { @apply rounded-full md:hidden; }
  .site-header-mobile { @apply absolute inset-x-0 top-full mt-2 flex flex-col gap-1 rounded-3xl border bg-card p-3 shadow-xl md:hidden; }
  .site-header-mobile-link { @apply rounded-2xl px-4 py-3 font-medium hover:bg-accent; }
  .site-header-mobile-actions { @apply mt-2 grid grid-cols-2 gap-2 border-t pt-3; }
  .site-header-drop-enter-active, .site-header-drop-leave-active { @apply transition duration-200; }
  .site-header-drop-enter-from, .site-header-drop-leave-to { @apply -translate-y-2 scale-[0.98] opacity-0; }
}
</style>
