<script setup lang="ts">
import { Download, Trash2, X } from '@lucide/vue'

const { me, tab, name, password, hasGoogle, nameChanged, busy, error, notice, go, saveName, savePassword } = useSettingsModal()
const route = useRoute()
const { open: deleteOpen, usesPassword, busy: deleting, error: deleteError, remove } = useDeleteAccount()
const exportUrl = EXPORT_URL
</script>

<template lang="pug">
.gradua-settings-modal(v-if="tab && me" role="dialog" aria-modal="true" aria-label="Configurações" @click.self="go(undefined)")
  .settings-card
    .settings-head
      h2.settings-title Configurações
      button.settings-close(type="button" aria-label="Fechar" @click="go(undefined)")
        X.size-5
    nav.settings-tabs(aria-label="Seções")
      button.settings-tab(
        v-for="t in settingsTabs" :key="t.id" type="button"
        :class="{ 'is-active': t.id === tab }" @click="go(t.id)"
      ) {{ t.label }}

    p.settings-notice(v-if="notice") {{ notice }}
    p.settings-error(v-if="error" role="alert") {{ error }}

    form.settings-form(v-if="tab === 'account'" @submit.prevent="saveName")
      label.settings-label
        span Nome
        input.field.settings-input(v-model="name" required maxlength="150" autocomplete="name")
      .settings-label
        span E-mail
        p.settings-value {{ me.email }}
        small.settings-hint(v-if="me.emailVerified") Confirmado.
        small.settings-hint(v-else) Ainda não confirmado: veja o link no seu e-mail.
      button.btn-primary(type="submit" :disabled="busy || !nameChanged") Salvar
    .settings-data(v-if="tab === 'account'")
      SettingsActionRow(title="Seus dados" text="Baixe tudo o que o Gradua Aí guarda sobre você, num arquivo JSON.")
        Button(variant="outline" as-child)
          a(:href="exportUrl" download)
            Download(data-icon="inline-start")
            | Baixar meus dados
      SettingsActionRow(title="Excluir conta" text="A conta sai do ar e é apagada de vez em 30 dias, com os cursos e os planos." danger)
        Button(variant="destructive" @click="deleteOpen = true")
          Trash2(data-icon="inline-start")
          | Excluir conta
      SettingsDeleteAccountDialog(
        v-model:open="deleteOpen" :uses-password="usesPassword" :busy="deleting"
        :error="deleteError" @confirm="remove")

    template(v-else)
      form.settings-form(v-if="me.hasPassword" @submit.prevent="savePassword")
        label.settings-label
          span Senha atual
          input.field.settings-input(v-model="password.current" type="password" required autocomplete="current-password")
        label.settings-label
          span Nova senha
          input.field.settings-input(v-model="password.next" type="password" required minlength="8" maxlength="72" autocomplete="new-password")
          small.settings-hint Pelo menos 8 caracteres.
        button.btn-primary(type="submit" :disabled="busy") Trocar senha
      p.settings-text(v-else)
        | Sua conta entra pelo Google e ainda não tem senha. Para criar uma, use
        NuxtLink.settings-link(:to="{ query: { ...route.query, settings: undefined, auth: 'forgot' } }")  esqueci a senha
        | .
      .settings-label
        span Google
        p.settings-value {{ hasGoogle ? 'Conta Google ligada' : 'Não ligado' }}
</template>

<style>
.gradua-settings-modal {
  @apply fixed inset-0 z-50 flex items-center justify-center bg-ink/40 p-4;
  .settings-card { @apply w-full max-w-md space-y-4 rounded-xl bg-white p-6 shadow-xl; }
  .settings-head { @apply flex items-center justify-between; }
  .settings-title { @apply font-display text-xl font-bold text-ink; }
  .settings-close { @apply rounded-lg p-1 text-muted-foreground hover:bg-canvas hover:text-ink; }
  .settings-tabs { @apply flex gap-1 border-b border-line; }
  .settings-tab { @apply -mb-px border-b-2 border-transparent px-3 py-2 text-sm font-medium text-muted-foreground hover:text-ink; }
  .settings-tab.is-active { @apply border-brand text-ink; }
  .settings-form { @apply space-y-3; }
  .settings-data { @apply space-y-4; }
  .settings-label { @apply flex flex-col gap-1 text-sm font-medium text-ink; }
  .settings-input { @apply h-10 w-full; }
  .settings-value { @apply text-sm font-normal text-ink; }
  .settings-hint { @apply text-xs font-normal text-muted-foreground; }
  .settings-text { @apply text-sm text-muted-foreground; }
  .settings-link { @apply font-medium text-brand hover:underline; }
  .settings-notice { @apply rounded-lg bg-success-soft px-3 py-2 text-sm text-ink; }
  .settings-error { @apply rounded-lg bg-highlight-soft px-3 py-2 text-sm text-ink; }
}
</style>
