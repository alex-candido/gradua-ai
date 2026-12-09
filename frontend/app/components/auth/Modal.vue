<script setup lang="ts">
import { X } from '@lucide/vue'

const { view, form, busy, error, notice, google, open, close, submit } = useAuthModal()
</script>

<template lang="pug">
.gradua-auth-modal(v-if="view" role="dialog" aria-modal="true" :aria-label="authTitles[view]" @click.self="close")
  .auth-modal-card
    .auth-modal-head
      h2.auth-modal-title {{ authTitles[view] }}
      button.auth-modal-close(type="button" aria-label="Fechar" @click="close")
        X.size-5

    p.auth-modal-notice(v-if="notice") {{ notice }}
    p.auth-modal-error(v-if="error" role="alert") {{ error }}

    template(v-if="view === 'confirm'")
      p.auth-modal-text(v-if="busy") Confirmando…
      button.btn-primary.w-full(v-else type="button" @click="close") Continuar

    form.auth-modal-form(v-else-if="!(view === 'forgot' && notice)" @submit.prevent="submit")
      label.auth-modal-label(v-if="view === 'signup'")
        span Nome
        input.field.auth-modal-input(v-model="form.name" required maxlength="150" autocomplete="name")
      label.auth-modal-label(v-if="view !== 'reset'")
        span E-mail
        input.field.auth-modal-input(v-model="form.email" type="email" required autocomplete="email")
      label.auth-modal-label(v-if="view !== 'forgot'")
        span {{ view === 'reset' ? 'Nova senha' : 'Senha' }}
        input.field.auth-modal-input(
          v-model="form.password" type="password" required minlength="8" maxlength="72"
          :autocomplete="view === 'login' ? 'current-password' : 'new-password'"
        )
        small.auth-modal-hint(v-if="view !== 'login'") Pelo menos 8 caracteres.
      button.btn-primary.w-full(type="submit" :disabled="busy") {{ busy ? 'Aguarde…' : authTitles[view] }}

    template(v-if="view === 'login' || view === 'signup'")
      a.btn-secondary.w-full(v-if="google" href="/oauth2/authorization/google") Entrar com Google
      .auth-modal-links
        button.auth-modal-link(v-if="view === 'login'" type="button" @click="open('forgot')") Esqueci a senha
        button.auth-modal-link(v-if="view === 'login'" type="button" @click="open('signup')") Criar conta
        button.auth-modal-link(v-else type="button" @click="open('login')") Já tenho conta
    .auth-modal-links(v-if="view === 'forgot'")
      button.auth-modal-link(type="button" @click="open('login')") Voltar para entrar
</template>

<style>
.gradua-auth-modal {
  @apply fixed inset-0 z-50 flex items-center justify-center bg-ink/40 p-4;
  .auth-modal-card { @apply w-full max-w-sm space-y-4 rounded-xl bg-white p-6 shadow-xl; }
  .auth-modal-head { @apply flex items-center justify-between; }
  .auth-modal-title { @apply font-display text-xl font-bold text-ink; }
  .auth-modal-close { @apply rounded-lg p-1 text-muted-foreground hover:bg-canvas hover:text-ink; }
  .auth-modal-form { @apply space-y-3; }
  .auth-modal-label { @apply flex flex-col gap-1 text-sm font-medium text-ink; }
  .auth-modal-input { @apply h-10 w-full; }
  .auth-modal-hint { @apply text-xs font-normal text-muted-foreground; }
  .auth-modal-text { @apply text-sm text-muted-foreground; }
  .auth-modal-notice { @apply rounded-lg bg-success-soft px-3 py-2 text-sm text-ink; }
  .auth-modal-error { @apply rounded-lg bg-highlight-soft px-3 py-2 text-sm text-ink; }
  .auth-modal-links { @apply flex justify-between text-sm; }
  .auth-modal-link { @apply font-medium text-brand hover:underline; }
}
</style>
