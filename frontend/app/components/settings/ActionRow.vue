<script setup lang="ts">
const props = defineProps<{ title: string, text: string, danger?: boolean }>()
</script>

<template lang="pug">
.gradua-action-row(:class="{ 'is-danger': props.danger }")
  .action-row-text
    h3.action-row-title {{ props.title }}
    p.action-row-description {{ props.text }}
  .action-row-action
    slot
</template>

<style>
.gradua-action-row {
  @apply flex flex-col gap-3 border-t border-line pt-4 sm:flex-row sm:items-center sm:justify-between;
  .action-row-text { @apply min-w-0 space-y-0.5; }
  .action-row-title { @apply text-sm font-semibold text-ink; }
  .action-row-description { @apply text-sm text-muted-foreground; }
  .action-row-action { @apply shrink-0; }
  &.is-danger .action-row-title { @apply text-destructive; }
}
</style>
