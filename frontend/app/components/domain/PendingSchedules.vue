<script setup lang="ts">
import { Plus } from '@lucide/vue'

defineProps<{ courses: { code: string, name: string }[] }>()
const emit = defineEmits<{ add: [code: string] }>()
</script>

<template lang="pug">
section.gradua-pending-schedules(aria-label="Cadeiras sem horário")
  h2.pending-title Sem horário ainda
  ul.pending-list
    li.pending-item(v-for="c in courses" :key="c.code")
      span.pending-text
        span.pending-name {{ c.name }}
        span.pending-code {{ c.code }}
      Button(size="sm" variant="outline" @click="emit('add', c.code)")
        Plus(data-icon="inline-start")
        | Adicionar
</template>

<style>
.gradua-pending-schedules {
  @apply flex flex-col gap-3 rounded-2xl border border-dashed p-4;
  .pending-title { @apply text-sm font-semibold; }
  .pending-list { @apply flex flex-col divide-y; }
  .pending-item { @apply flex items-center justify-between gap-3 py-2; }
  .pending-text { @apply flex min-w-0 flex-col; }
  .pending-name { @apply truncate text-sm font-medium; }
  .pending-code { @apply text-xs text-muted-foreground; }
}
</style>
