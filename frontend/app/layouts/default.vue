<template lang="pug">
.flex.min-h-screen.flex-col
  SiteHeader
  AuthEmailBanner
  main.flex-1
    slot
  SiteFooter
  AuthModal
  SettingsModal
  SiteBackToTop
</template>
