<script setup lang="ts">
import { Plus, Sparkles, Trash2 } from '@lucide/vue'
import type { ClassSlot } from '~/utils/schedule'

export interface ScheduleRow { weekday: number, startsAt: string, endsAt: string, room: string }

const props = withDefaults(defineProps<{ slots?: ClassSlot[], idPrefix?: string }>(), { slots: () => [], idPrefix: 'schedule' })
const rows = defineModel<ScheduleRow[]>({ default: () => [] })

const code = ref('')
const parsed = computed(() => code.value.trim() ? parseSigaa(code.value, props.slots) : null)
const preview = computed(() => parsed.value && !parsed.value.error ? capitalize(describeMeetings(parsed.value.meetings)) : '')
const capitalize = (t: string) => t.charAt(0).toUpperCase() + t.slice(1)
const ERRORS = { empty: '', format: 'Use o formato do SIGAA, como 24M12 ou 2M12 6T34.', slot: 'Esse horário não está no quadro da sua universidade.' } as const

// Um código válido substitui as linhas; a sala que já estava no mesmo dia continua.
watch(parsed, (p) => {
  if (!p || p.error) return
  rows.value = p.meetings.map(m => ({ ...m, room: rows.value.find(r => r.weekday === m.weekday)?.room ?? '' }))
})

const invalid = (r: ScheduleRow) => !!r.startsAt && !!r.endsAt && r.endsAt <= r.startsAt
const update = (i: number, patch: Partial<ScheduleRow>) => { rows.value = rows.value.map((r, j) => j === i ? { ...r, ...patch } : r) }
const remove = (i: number) => { rows.value = rows.value.filter((_, j) => j !== i) }
function add() {
  const last = rows.value[rows.value.length - 1]
  rows.value = [...rows.value, last ? { ...last, weekday: Math.min(last.weekday + 2, 6), room: last.room } : { weekday: 1, startsAt: '08:00', endsAt: '10:00', room: '' }]
}
</script>

<template lang="pug">
.gradua-schedule-input
  Field(v-if="slots.length")
    FieldLabel(:for="`${idPrefix}-sigaa`") Código do SIGAA
    Input(:id="`${idPrefix}-sigaa`" v-model="code" placeholder="Ex.: 24M12" autocomplete="off" spellcheck="false" :aria-invalid="!!parsed?.error")
    p.schedule-preview(v-if="preview" aria-live="polite")
      Sparkles(aria-hidden="true")
      | {{ preview }}
    FieldError(v-else-if="parsed?.error") {{ ERRORS[parsed.error] }}
    FieldDescription(v-else) Está no comprovante de matrícula, ao lado da turma. Preenche as aulas abaixo.

  fieldset.schedule-rows
    legend.schedule-legend Aulas
    p.schedule-empty(v-if="!rows.length") Nenhuma aula ainda.
    .schedule-row(v-for="(r, i) in rows" :key="i" :class="{ 'is-invalid': invalid(r) }")
      Select(:model-value="String(r.weekday)" @update:model-value="v => update(i, { weekday: Number(v) })")
        SelectTrigger.schedule-day(:aria-label="`Dia da aula ${i + 1}`")
          SelectValue
        SelectContent
          SelectItem(v-for="(d, k) in WEEKDAYS" :key="d" :value="String(k + 1)") {{ d }}
      .schedule-times
        Input.schedule-time(type="time" step="300" :model-value="r.startsAt" :aria-label="`Início da aula ${i + 1}`" @update:model-value="v => update(i, { startsAt: String(v) })")
        span.schedule-dash(aria-hidden="true") –
        Input.schedule-time(type="time" step="300" :model-value="r.endsAt" :aria-label="`Fim da aula ${i + 1}`" :aria-invalid="invalid(r)" @update:model-value="v => update(i, { endsAt: String(v) })")
      Input.schedule-room(:model-value="r.room" placeholder="Sala (opcional)" maxlength="60" :aria-label="`Sala da aula ${i + 1}`" @update:model-value="v => update(i, { room: String(v) })")
      Button.schedule-remove(variant="ghost" size="icon" :aria-label="`Remover aula ${i + 1}`" @click="remove(i)")
        Trash2
    p.schedule-row-error(v-if="rows.some(invalid)" role="alert") O fim da aula precisa ser depois do início.
    Button.self-start(variant="outline" size="sm" :disabled="rows.length >= 12" @click="add")
      Plus(data-icon="inline-start")
      | Aula
</template>

<style>
.gradua-schedule-input {
  @apply flex flex-col gap-5;
  .schedule-preview {
    @apply flex items-center gap-1.5 text-sm font-medium text-primary;
    svg { @apply size-4 shrink-0; }
  }
  .schedule-rows { @apply flex flex-col gap-2; }
  .schedule-legend { @apply mb-2 text-sm font-medium; }
  .schedule-empty { @apply rounded-xl border border-dashed py-4 text-center text-sm text-muted-foreground; }
  .schedule-row {
    @apply grid items-center gap-2 rounded-xl border bg-card p-2;
    grid-template-columns: minmax(0, 1fr) auto;
    &.is-invalid { @apply border-destructive; }
  }
  .schedule-day { @apply w-full capitalize; }
  .schedule-times { @apply col-span-2 row-start-2 flex items-center gap-1; }
  .schedule-time { @apply w-full tabular-nums; }
  .schedule-dash { @apply text-muted-foreground; }
  .schedule-room { @apply col-span-2 row-start-3; }
  .schedule-remove { @apply col-start-2 row-start-1 text-muted-foreground; }
  .schedule-row-error { @apply text-sm text-destructive; }
}
</style>
