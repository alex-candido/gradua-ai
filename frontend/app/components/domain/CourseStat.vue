<script setup lang="ts">
defineProps<{ label: string, value: string, hint?: string, highlight?: boolean }>()
</script>

<template lang="pug">
article.gradua-course-stat(:class="{ 'is-highlight': highlight }")
  p.stat-label
    slot(name="icon")
    | {{ label }}
  p.stat-value {{ value }}
  p.stat-hint(v-if="hint") {{ hint }}
</template>

<style>
.gradua-course-stat {
  @apply flex flex-col gap-1 rounded-2xl border bg-card p-4;
  .stat-label { @apply flex items-center gap-2 text-sm font-medium text-muted-foreground [&_svg]:size-4 [&_svg]:text-primary; }
  .stat-value { @apply mt-1 font-heading text-3xl font-bold tracking-tight tabular-nums; }
  .stat-hint { @apply text-xs text-muted-foreground; }
  &.is-highlight .stat-value { @apply text-highlight; }
}
</style>
