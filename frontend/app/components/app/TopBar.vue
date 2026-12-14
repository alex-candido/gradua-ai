<script setup lang="ts">
import { LogOut, Settings, Shield } from '@lucide/vue'

defineProps<{ course?: string, institution?: string }>()
const { me, isAdmin, settingsTo, initials, leave } = useSiteHeader()
const tabs = useAppTabs()
</script>

<template lang="pug">
header.gradua-app-top
  .app-top-row
    NuxtLink.app-top-home(to="/" aria-label="Gradua Aí, página inicial")
      SiteLogo
    .app-top-course(v-if="course")
      span.app-top-sep(aria-hidden="true") /
      slot(name="course")
        span.app-top-course-name {{ course }}
        span.app-top-institution(v-if="institution") {{ institution }}
    span.flex-1
    DropdownMenu(v-if="me")
      DropdownMenuTrigger(as-child)
        button.app-top-account(type="button" aria-label="Sua conta")
          Avatar.size-8
            AvatarFallback.app-top-avatar {{ initials }}
      DropdownMenuContent.w-56(align="end")
        DropdownMenuLabel
          p.truncate {{ me.name }}
          p.truncate.text-xs.font-normal.text-muted-foreground {{ me.email }}
        DropdownMenuSeparator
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
  nav.app-top-tabs(aria-label="Seções do app")
    NuxtLink.app-top-tab(v-for="t in tabs" :key="t.label" :to="t.to" exact-active-class="is-active")
      component(:is="t.icon")
      | {{ t.label }}
</template>

<style>
.gradua-app-top {
  @apply sticky top-0 z-30 border-b bg-card/90 backdrop-blur;
  .app-top-row { @apply mx-auto flex h-14 max-w-6xl items-center gap-3 px-4 sm:px-6; }
  .app-top-course { @apply flex min-w-0 items-center gap-2; }
  .app-top-sep { @apply text-border; }
  .app-top-course-name { @apply truncate text-sm font-semibold; }
  .app-top-institution { @apply hidden rounded-md bg-secondary px-1.5 py-0.5 text-xs font-semibold text-primary sm:inline; }
  .app-top-account { @apply rounded-full ring-offset-2 outline-none focus-visible:ring-2 focus-visible:ring-ring; }
  .app-top-avatar { @apply bg-primary text-xs font-semibold text-primary-foreground; }
  .app-top-tabs { @apply mx-auto hidden max-w-6xl gap-1 px-4 sm:flex sm:px-6; }
  .app-top-tab {
    @apply -mb-px flex items-center gap-2 border-b-2 border-transparent px-3 py-2.5 text-sm font-medium text-muted-foreground transition hover:text-foreground [&_svg]:size-4;
    &.is-active { @apply border-primary text-foreground; }
  }
}
</style>
