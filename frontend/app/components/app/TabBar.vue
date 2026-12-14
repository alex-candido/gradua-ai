<script setup lang="ts">
const tabs = useAppTabs()
</script>

<template lang="pug">
nav.gradua-app-tabbar(aria-label="Seções do app")
  NuxtLink.app-tabbar-item(v-for="t in tabs" :key="t.label" :to="t.to" exact-active-class="is-active")
    component(:is="t.icon")
    span {{ t.label }}
</template>

<style>
.gradua-app-tabbar {
  @apply fixed inset-x-0 bottom-0 z-30 grid grid-cols-2 border-t bg-card/95 pb-[env(safe-area-inset-bottom)] backdrop-blur sm:hidden;
  .app-tabbar-item {
    @apply flex flex-col items-center gap-0.5 py-2 text-xs font-medium text-muted-foreground [&_svg]:size-5;
    &.is-active { @apply text-primary; }
  }
}
</style>
