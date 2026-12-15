<script setup lang="ts">
const { me, resend } = useAuth()
const sent = ref(false)

async function send() {
  await resend()
  sent.value = true
}
</script>

<template lang="pug">
.gradua-auth-email-banner(v-if="me && !me.emailVerified")
  SiteContainer
    p.email-banner-text
      | Confirme seu e-mail ({{ me.email }}) pelo link que enviamos.
      span(v-if="sent")  Enviamos de novo.
      button.email-banner-button(v-else type="button" @click="send") Reenviar
</template>

<style>
.gradua-auth-email-banner {
  @apply border-b border-highlight/30 bg-highlight-soft text-sm text-ink;
  .email-banner-text { @apply py-2; }
  .email-banner-button { @apply ml-2 font-semibold text-brand hover:underline; }
}
</style>
