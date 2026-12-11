<script setup lang="ts">
import { BellRing } from '@lucide/vue'

defineProps<{ title: string, text: string, action?: string, dismissible?: boolean }>()
const emit = defineEmits<{ act: [], dismiss: [] }>()
</script>

<template lang="pug">
aside.gradua-task-card(role="status")
  span.task-icon(aria-hidden="true")
    BellRing
  .task-body
    p.task-title {{ title }}
    p.task-text {{ text }}
  .task-actions
    Button(v-if="dismissible" size="sm" variant="ghost" @click="emit('dismiss')") Agora não
    Button(v-if="action" size="sm" @click="emit('act')") {{ action }}
</template>

<style>
.gradua-task-card {
  @apply flex flex-wrap items-center gap-3 rounded-2xl border border-highlight/30 bg-highlight-soft/60 p-4 sm:flex-nowrap;
  .task-icon { @apply grid size-10 shrink-0 place-items-center rounded-xl bg-highlight text-white [&_svg]:size-5; }
  .task-body { @apply min-w-0 flex-1; }
  .task-title { @apply font-semibold; }
  .task-text { @apply text-sm text-muted-foreground; }
  .task-actions { @apply flex w-full justify-end gap-2 sm:w-auto; }
}
</style>
