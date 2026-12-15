<script setup lang="ts">
import { CircleCheck, CircleSlash } from '@lucide/vue'
import type { Week } from '~/types/gradua'

const props = defineProps<{ week: Week | null }>()
const emit = defineEmits<{ saved: [] }>()
const open = defineModel<boolean>('open', { default: false })
const api = useApi()
const route = useRoute()
const slots = useClassSlots()
const text = ref('')
const saving = ref(false)
const failed = ref(false)

watch(open, (isOpen) => { if (isOpen) { text.value = ''; failed.value = false } })

const courses = computed(() => props.week?.courses ?? [])
const result = computed(() => matchEnrollmentList(text.value, courses.value.map(c => c.code), slots.value))
const nameOf = (code: string) => courses.value.find(c => c.code === code)?.name ?? code

// O PUT troca aulas e professor: quem já tinha professor continua com ele.
async function save() {
  saving.value = true
  failed.value = false
  try {
    await api(`/api/v1/me/plans/${route.params.id}/week`, {
      method: 'PUT',
      body: { courses: result.value.matched.map(m => ({ code: m.code, meetings: m.meetings, teacher: courses.value.find(c => c.code === m.code)?.teacher ?? null })) },
    })
    emit('saved')
    open.value = false
  }
  catch {
    failed.value = true
  }
  finally {
    saving.value = false
  }
}
</script>

<template lang="pug">
PanelSheet(v-model:open="open" title="Colar a lista do comprovante" description="Copie as linhas das turmas no comprovante de matrícula do SIGAA e cole aqui.")
  .gradua-schedule-paste
    Field
      FieldLabel(for="paste-list") Lista de turmas
      Textarea#paste-list(v-model="text" rows="6" :placeholder="'CK0211 - FUNDAMENTOS DE PROGRAMAÇÃO  01  24M12\\nCK0154 - CÁLCULO I  01  35T34'" spellcheck="false")
      FieldDescription(v-if="!slots.length") Sua universidade ainda não tem o quadro de horários do SIGAA. Ponha os horários à mão em cada cadeira.
    template(v-if="text.trim()")
      section.paste-group(v-if="result.matched.length" aria-label="Encontradas")
        h3.paste-title {{ result.matched.length }} {{ result.matched.length === 1 ? 'cadeira encontrada' : 'cadeiras encontradas' }}
        ul.paste-list
          li.paste-item(v-for="m in result.matched" :key="m.code")
            CircleCheck.paste-ok(aria-hidden="true")
            span.paste-text
              span.paste-name {{ nameOf(m.code) }}
              span.paste-meta.capitalize-first {{ describeMeetings(m.meetings) }}
      section.paste-group(v-if="result.unknown.length" aria-label="Ficaram de fora")
        h3.paste-title Ficaram de fora
        ul.paste-list
          li.paste-item(v-for="code in result.unknown" :key="code")
            CircleSlash.paste-off(aria-hidden="true")
            span.paste-text
              span.paste-name {{ code }}
              span.paste-meta Não está na sua matrícula de {{ week?.term }}.
      p.paste-none(v-if="!result.matched.length && !result.unknown.length") Nenhuma linha com código de cadeira e horário (como CK0211 … 24M12).
    p.paste-error(v-if="failed" role="alert") Não deu para salvar. Tente de novo.
  template(#footer)
    Button.w-full(:disabled="!result.matched.length || saving" @click="save") {{ saving ? 'Salvando…' : result.matched.length > 1 ? `Salvar as ${result.matched.length}` : 'Salvar' }}
</template>

<style>
.gradua-schedule-paste {
  @apply flex flex-col gap-5;
  .paste-group { @apply flex flex-col gap-2; }
  .paste-title { @apply text-sm font-semibold; }
  .paste-list { @apply flex flex-col divide-y rounded-xl border bg-card; }
  .paste-item { @apply flex items-start gap-3 p-3; }
  .paste-ok { @apply mt-0.5 size-4 shrink-0 text-primary; }
  .paste-off { @apply mt-0.5 size-4 shrink-0 text-muted-foreground; }
  .paste-text { @apply flex min-w-0 flex-col; }
  .paste-name { @apply truncate text-sm font-medium; }
  .paste-meta { @apply text-xs text-muted-foreground; }
  .capitalize-first::first-letter { @apply uppercase; }
  .paste-none, .paste-error { @apply text-sm text-muted-foreground; }
  .paste-error { @apply text-destructive; }
}
</style>
