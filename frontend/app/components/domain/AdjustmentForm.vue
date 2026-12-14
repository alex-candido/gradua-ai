<script setup lang="ts">
import { AlertTriangle, Ban, Clock, Pin, Undo2 } from '@lucide/vue'

export type AdjustmentKind = 'pin' | 'defer' | 'drop'
export interface CurrentAdjustment { kind: AdjustmentKind, term: string | null, expired: boolean }

const props = withDefaults(defineProps<{
  terms: string[]
  planned?: string | null
  current?: CurrentAdjustment | null
  canDrop?: boolean
  saving?: boolean
  error?: string
}>(), { planned: null, current: null, canDrop: false, saving: false, error: '' })
const emit = defineEmits<{ save: [{ kind: AdjustmentKind, term: string | null }], undo: [] }>()

const { kind, term, kinds, status, changed } = useAdjustmentForm(props)
const icons = { pin: Pin, defer: Clock, drop: Ban }
</script>

<template lang="pug">
.gradua-adjustment-form
  p.adjust-status
    component(:is="icons[current.kind]" v-if="current")
    | {{ status }}
  Alert(v-if="current?.expired")
    AlertTriangle
    AlertDescription Este ajuste já passou e não conta mais no plano.
  p.adjust-question O que fazer com esta cadeira?
  .adjust-kinds(role="radiogroup" aria-label="Ajuste")
    button.adjust-kind(
      v-for="k in kinds" :key="k.value" type="button" role="radio" :aria-checked="kind === k.value"
      :class="{ 'is-selected': kind === k.value }" @click="kind = k.value") {{ k.label }}
  .adjust-term(v-if="kind !== 'drop'")
    Label.adjust-label(for="adjust-term") {{ kind === 'pin' ? 'Fixar no semestre' : 'Só a partir de' }}
    Select(v-model="term")
      SelectTrigger#adjust-term.w-full
        SelectValue(placeholder="Escolha o semestre")
      SelectContent
        SelectItem(v-for="t in terms" :key="t" :value="t") {{ t }}
  p.adjust-note(v-if="kind === 'pin'") Fixar não confere os pré-requisitos: confira se dá para cursar antes.
  p.adjust-note(v-else-if="kind === 'defer'") A cadeira só entra no plano a partir deste semestre.
  p.adjust-note(v-else) A cadeira sai do plano. As horas de optativas que faltam continuam contando.
  p.adjust-error(v-if="error" role="alert") {{ error }}
  .adjust-actions
    Button.w-full(:disabled="saving || !changed || (kind !== 'drop' && !term)" @click="emit('save', { kind, term: kind === 'drop' ? null : term })")
      | {{ saving ? 'Salvando…' : 'Salvar e refazer o plano' }}
    Button.w-full(v-if="current" variant="ghost" :disabled="saving" @click="emit('undo')")
      Undo2(data-icon="inline-start")
      | Desfazer ajuste
</template>

<style>
.gradua-adjustment-form {
  @apply flex flex-col gap-3;
  .adjust-status { @apply flex items-center gap-2 text-sm font-semibold [&_svg]:size-4 [&_svg]:text-primary; }
  .adjust-question { @apply text-sm text-muted-foreground; }
  .adjust-kinds { @apply flex flex-wrap gap-2; }
  .adjust-kind {
    @apply rounded-full border bg-card px-3.5 py-1.5 text-sm font-medium transition;
    @apply hover:border-primary/40 focus-visible:ring-4 focus-visible:ring-ring/20 focus-visible:outline-none;
    &.is-selected { @apply border-primary bg-primary text-primary-foreground; }
  }
  .adjust-term { @apply flex flex-col gap-1.5; }
  .adjust-label { @apply text-sm font-medium; }
  .adjust-note { @apply text-xs text-muted-foreground; }
  .adjust-error { @apply text-sm text-destructive; }
  .adjust-actions { @apply mt-1 flex flex-col gap-1; }
}
</style>
