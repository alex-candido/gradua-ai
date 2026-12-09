<script setup lang="ts">
import { X } from '@lucide/vue'

type Tab = 'account' | 'security'
const tabs: { id: Tab, label: string }[] = [{ id: 'account', label: 'Conta' }, { id: 'security', label: 'Segurança' }]

const route = useRoute()
const router = useRouter()
const auth = useAuth()
const me = auth.me

const tab = computed(() => (me.value ? tabs.find(t => t.id === route.query.settings)?.id : undefined) ?? null)
const name = ref('')
const password = reactive({ current: '', next: '' })
const error = ref('')
const notice = ref('')
const busy = ref(false)

watch(tab, () => {
  name.value = me.value?.name ?? ''
  password.current = ''
  password.next = ''
  error.value = ''
  notice.value = ''
}, { immediate: true })

function go(next: Tab | undefined) {
  router.replace({ query: { ...route.query, settings: next } })
}

async function run(action: () => Promise<unknown>, done: string) {
  busy.value = true
  error.value = ''
  notice.value = ''
  try {
    await action()
    notice.value = done
  } catch (e) {
    error.value = errorMessage(e)
  } finally {
    busy.value = false
  }
}

const saveName = () => run(() => auth.updateName(name.value), 'Nome atualizado.')
const savePassword = () => run(async () => {
  await auth.changePassword(password.current, password.next)
  password.current = ''
  password.next = ''
}, 'Senha trocada.')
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
        v-for="t in tabs" :key="t.id" type="button"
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
      button.btn-primary(type="submit" :disabled="busy || name.trim() === me.name") Salvar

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
        p.settings-value {{ me.loginMethods.includes('GOOGLE') ? 'Conta Google ligada' : 'Não ligado' }}
</template>

<style>
.gradua-settings-modal {
  @apply fixed inset-0 z-50 flex items-center justify-center bg-ink/40 p-4;
  .settings-card { @apply w-full max-w-md space-y-4 rounded-xl bg-white p-6 shadow-xl; }
  .settings-head { @apply flex items-center justify-between; }
  .settings-title { @apply font-display text-xl font-bold text-ink; }
  .settings-close { @apply rounded-lg p-1 text-muted hover:bg-canvas hover:text-ink; }
  .settings-tabs { @apply flex gap-1 border-b border-line; }
  .settings-tab { @apply -mb-px border-b-2 border-transparent px-3 py-2 text-sm font-medium text-muted hover:text-ink; }
  .settings-tab.is-active { @apply border-brand text-ink; }
  .settings-form { @apply space-y-3; }
  .settings-label { @apply flex flex-col gap-1 text-sm font-medium text-ink; }
  .settings-input { @apply h-10 w-full; }
  .settings-value { @apply text-sm font-normal text-ink; }
  .settings-hint { @apply text-xs font-normal text-muted; }
  .settings-text { @apply text-sm text-muted; }
  .settings-link { @apply font-medium text-brand hover:underline; }
  .settings-notice { @apply rounded-lg bg-success-soft px-3 py-2 text-sm text-ink; }
  .settings-error { @apply rounded-lg bg-accent-soft px-3 py-2 text-sm text-ink; }
}
</style>
