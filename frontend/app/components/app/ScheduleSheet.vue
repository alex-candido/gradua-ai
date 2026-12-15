<script setup lang="ts">
import { TriangleAlert } from '@lucide/vue'
import type { Week } from '~/types/gradua'

const props = defineProps<{ code: string | null, week: Week | null }>()
const emit = defineEmits<{ saved: [] }>()
const open = defineModel<boolean>('open', { default: false })
const { course, slots, rows, teacher, saving, failed, valid, hasSaved, clashText, save, remove } = useScheduleSheet(
  open, toRef(props, 'code'), toRef(props, 'week'), async () => emit('saved'))
</script>

<template lang="pug">
PanelSheet(v-model:open="open" :title="course?.name ?? 'Horário'" :description="course ? `${course.code} · ${week?.term}` : undefined")
  .gradua-schedule-sheet
    ScheduleInput(v-model="rows" :slots="slots")
    Field
      FieldLabel(for="schedule-teacher") Professor
      Input#schedule-teacher(v-model="teacher" placeholder="Opcional" maxlength="120" autocomplete="off")
    Alert(v-if="clashText.length" variant="destructive")
      TriangleAlert
      AlertTitle Choque de horário
      AlertDescription
        p(v-for="t in clashText" :key="t") {{ t }}. Dá para salvar assim mesmo.
    p.schedule-sheet-error(v-if="failed" role="alert") Não deu para salvar. Tente de novo.
  template(#footer)
    .schedule-sheet-footer
      Button.w-full(:disabled="!valid || !!saving" @click="save") {{ saving === 'save' ? 'Salvando…' : 'Salvar horário' }}
      Button.w-full(v-if="hasSaved" variant="ghost" :disabled="!!saving" @click="remove") {{ saving === 'remove' ? 'Removendo…' : 'Remover horário' }}
</template>

<style>
.gradua-schedule-sheet {
  @apply flex flex-col gap-6;
  .schedule-sheet-error { @apply text-sm text-destructive; }
}
.schedule-sheet-footer { @apply flex w-full flex-col gap-2; }
</style>
