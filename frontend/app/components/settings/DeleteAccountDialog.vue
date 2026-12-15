<script setup lang="ts">
import { Trash2 } from '@lucide/vue'

const props = defineProps<{ usesPassword: boolean, busy?: boolean, error?: string }>()
const emit = defineEmits<{ confirm: [value: string] }>()
const open = defineModel<boolean>('open', { default: false })
const word = DELETE_WORD
const value = ref('')
watch(open, () => { value.value = '' })
const ready = computed(() => props.usesPassword ? value.value.length > 0 : value.value.trim().toUpperCase() === word)
</script>

<template lang="pug">
Dialog(v-model:open="open")
  DialogContent.gradua-delete-account
    DialogHeader
      DialogTitle Excluir a sua conta?
      DialogDescription
        | A conta sai do ar agora e, em 30 dias, é apagada de vez, com os cursos, o histórico e os planos.
        | Até lá, basta entrar de novo para mantê-la. Se quiser guardar uma cópia, baixe os seus dados antes.
    form.delete-account-form(@submit.prevent="ready && emit('confirm', value)")
      Field(v-if="props.usesPassword")
        FieldLabel(for="delete-account-password") Sua senha
        PasswordInput(v-model="value" id="delete-account-password" autocomplete="current-password")
      Field(v-else)
        FieldLabel(for="delete-account-word") Digite {{ word }} para confirmar
        Input#delete-account-word(v-model="value" autocomplete="off" autocapitalize="characters")
      p.delete-account-error(v-if="props.error" role="alert") {{ props.error }}
      DialogFooter
        Button(type="button" variant="outline" @click="open = false") Cancelar
        Button(type="submit" variant="destructive" :disabled="!ready || props.busy")
          Trash2(data-icon="inline-start")
          | {{ props.busy ? 'Excluindo…' : 'Excluir conta' }}
</template>

<style>
.gradua-delete-account {
  .delete-account-form { @apply space-y-4; }
  .delete-account-error { @apply text-sm text-destructive; }
}
</style>
