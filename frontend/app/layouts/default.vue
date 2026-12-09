<template lang="pug">
.flex.min-h-screen.flex-col
  SiteUpdateBar
  SiteHeader
  AuthEmailBanner
  main.flex-1
    slot
  SiteFooter
  AuthModal
  SettingsModal
</template>
