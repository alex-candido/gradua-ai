<template lang="pug">
.flex.min-h-screen.flex-col
  SiteUpdateBar
  SiteHeader
  main.flex-1
    slot
  SiteFooter
</template>
