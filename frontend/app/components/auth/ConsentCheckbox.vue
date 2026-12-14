<script setup lang="ts">
defineProps<{ id: string }>()
const accepted = defineModel<boolean>({ default: false })
</script>

<template lang="pug">
.gradua-auth-consent-checkbox
  Checkbox(:id="id" v-model="accepted" required)
  label.consent-text(:for="id")
    | Li e aceito os
    |
    NuxtLink.consent-link(to="/transparency/terms" target="_blank") Termos de uso
    |
    | e a
    |
    NuxtLink.consent-link(to="/transparency/privacy" target="_blank") Política de privacidade
    | .
</template>

<style>
.gradua-auth-consent-checkbox {
  @apply flex items-start gap-3;
  [data-slot="checkbox"] { @apply mt-0.5; }
  .consent-text { @apply text-sm leading-snug text-muted-foreground; }
  .consent-link { @apply font-medium text-foreground underline underline-offset-4 hover:text-primary; }
}
</style>
