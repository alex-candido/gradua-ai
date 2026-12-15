<script setup lang="ts">
import { MailCheck, TriangleAlert } from '@lucide/vue'

const {
  view, heading, form, busy, error, notice, sentTo, cooldown, confirmed, locked, me, google,
  open, close, submit, sendForgot, resendConfirmation, leave,
} = useAuthModal()

const wide = computed(() => view.value === 'login' || view.value === 'signup')
const withGoogle = computed(() => google.value && (view.value === 'login' || view.value === 'signup'))
const showForm = computed(() => view.value !== 'confirm' && !(view.value === 'forgot' && sentTo.value))
const submitLabel = computed(() => ({
  login: 'Entrar', signup: 'Criar conta', forgot: 'Enviar link', reset: 'Criar nova senha', consent: 'Aceitar e continuar', restore: 'Manter minha conta', confirm: '',
})[view.value ?? 'confirm'])
const canSubmit = computed(() => !busy.value && (view.value !== 'signup' && view.value !== 'consent' || form.accepted))

function guard(event: Event) {
  if (locked.value) event.preventDefault()
}
</script>

<template lang="pug">
Dialog(:open="!!view" @update:open="(value) => !value && close()")
  DialogContent.gradua-auth-dialog(
    :class="{ 'is-wide': wide }" :show-close-button="!locked" @interact-outside="guard" @escape-key-down="guard")
    AuthBrandPanel.auth-dialog-panel(v-if="wide")
    .auth-dialog-main
      DialogHeader.auth-dialog-header
        DialogTitle.auth-dialog-title {{ heading.title }}
        DialogDescription.auth-dialog-description {{ heading.description }}

      .auth-dialog-body
        Alert(v-if="notice")
          MailCheck
          AlertDescription {{ notice }}
        Alert(v-if="error" variant="destructive" role="alert")
          TriangleAlert
          AlertDescription {{ error }}

        template(v-if="withGoogle")
          AuthGoogleButton
          FieldSeparator.auth-dialog-separator ou continue com e-mail

        form.auth-dialog-form(v-if="showForm" @submit.prevent="submit")
          fieldset.auth-dialog-fields(:disabled="busy")
            Field(v-if="view === 'signup'")
              FieldLabel(for="auth-name") Nome
              Input#auth-name(v-model="form.name" required maxlength="150" autocomplete="name" placeholder="Seu nome completo")
            Field(v-if="view === 'login' || view === 'signup' || view === 'forgot'")
              FieldLabel(for="auth-email") E-mail
              Input#auth-email(v-model="form.email" type="email" required autocomplete="email" placeholder="voce@exemplo.com")
            Field(v-if="view === 'login'")
              .auth-dialog-label-row
                FieldLabel(for="auth-password") Senha
                button.auth-dialog-link(type="button" @click="open('forgot')") Esqueci a senha
              PasswordInput(id="auth-password" v-model="form.password" autocomplete="current-password" placeholder="Sua senha")
            Field(v-if="view === 'signup' || view === 'reset'")
              FieldLabel(for="auth-new-password") {{ view === 'reset' ? 'Nova senha' : 'Senha' }}
              PasswordInput(id="auth-new-password" v-model="form.password" autocomplete="new-password" strength placeholder="Mínimo de 8 caracteres")
            AuthConsentCheckbox(v-if="view === 'signup' || view === 'consent'" id="auth-consent" v-model="form.accepted")
            Button.auth-dialog-submit(type="submit" :disabled="!canSubmit")
              Spinner(v-if="busy")
              span {{ busy ? 'Aguarde…' : submitLabel }}

        template(v-if="view === 'forgot' && sentTo")
          Button.auth-dialog-submit(variant="outline" :disabled="busy || cooldown > 0" @click="sendForgot")
            | {{ cooldown > 0 ? `Reenviar em ${cooldown} s` : 'Reenviar o link' }}

        template(v-if="view === 'confirm'")
          p.auth-dialog-status(v-if="busy")
            Spinner
            span Confirmando…
          template(v-else-if="confirmed")
            Alert
              MailCheck
              AlertDescription E-mail confirmado. Obrigado!
            Button.auth-dialog-submit(@click="close") Continuar
          template(v-else-if="error")
            Button.auth-dialog-submit(v-if="me" variant="outline" @click="resendConfirmation") Enviar um novo link
            Button.auth-dialog-submit(v-else variant="outline" @click="open('login')") Entrar para pedir um novo link

      .auth-dialog-footer
        template(v-if="view === 'login'")
          span Não tem conta?
          button.auth-dialog-link(type="button" @click="open('signup')") Criar conta
        template(v-else-if="view === 'signup'")
          span Já tem conta?
          button.auth-dialog-link(type="button" @click="open('login')") Entrar
        template(v-else-if="view === 'forgot'")
          button.auth-dialog-link(type="button" @click="open('login')") Voltar para entrar
        template(v-else-if="view === 'reset' && error")
          button.auth-dialog-link(type="button" @click="open('forgot')") Pedir um novo link
        template(v-else-if="view === 'restore'")
          span Não quer manter?
          button.auth-dialog-link(type="button" @click="leave") Sair da conta
        template(v-else-if="view === 'consent'")
          span Não quer aceitar agora?
          button.auth-dialog-link(type="button" @click="leave") Sair da conta
</template>

<style>
.gradua-auth-dialog {
  @apply gap-0 p-0 sm:max-w-sm;
  &.is-wide { @apply overflow-hidden sm:max-w-3xl md:grid-cols-[1fr_1.1fr]; }
  .auth-dialog-main { @apply flex flex-col gap-5 p-6; }
  &.is-wide .auth-dialog-main { @apply md:p-8; }
  .auth-dialog-header { @apply gap-1.5 pr-8 text-left; }
  .auth-dialog-title { @apply font-heading text-xl font-semibold; }
  .auth-dialog-description { @apply text-sm text-muted-foreground; }
  .auth-dialog-body { @apply flex flex-col gap-4; }
  .auth-dialog-separator [data-slot="field-separator-content"] { @apply bg-popover text-xs; }
  .auth-dialog-fields { @apply flex flex-col gap-4 disabled:opacity-80; }
  .auth-dialog-label-row { @apply flex items-center justify-between; }
  .auth-dialog-submit { @apply w-full; }
  .auth-dialog-status { @apply flex items-center gap-2 text-sm text-muted-foreground; }
  .auth-dialog-footer { @apply flex flex-wrap items-center justify-center gap-1 text-sm text-muted-foreground; }
  .auth-dialog-footer:empty { @apply hidden; }
  .auth-dialog-link { @apply font-medium text-primary underline-offset-4 hover:underline; }
}

@media (max-width: 767px) {
  .gradua-auth-dialog .auth-dialog-panel {
    @apply gap-1 px-5 pt-14 pb-6;
    .brand-panel-path { @apply top-3 right-3 size-16; }
    .brand-panel-title { @apply pr-16 text-xl; }
    .brand-panel-perks { @apply hidden; }
  }
}

@media (max-width: 639px) {
  .gradua-auth-dialog.is-wide {
    @apply inset-0 h-dvh max-h-none overflow-y-auto rounded-none ring-0 content-start;
    [data-slot="dialog-close"] { @apply top-3 right-auto left-3 text-primary-foreground hover:bg-primary-foreground/10 hover:text-primary-foreground; }
    .auth-dialog-header { @apply pr-0; }
    [data-slot="input"], [data-slot="input-group"], .auth-dialog-submit, .gradua-auth-google-button { @apply h-12 text-base; }
  }
  .gradua-auth-dialog {
    @apply top-auto bottom-0 left-0 max-h-[92dvh] max-w-full translate-x-0 translate-y-0 overflow-y-auto rounded-b-none;
    .auth-dialog-main { @apply pb-[max(1.5rem,env(safe-area-inset-bottom))]; }
  }
}
</style>
