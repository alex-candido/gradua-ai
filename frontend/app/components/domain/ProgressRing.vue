<script setup lang="ts">
const props = withDefaults(defineProps<{ value: number, size?: 'lg' | 'sm', caption?: string }>(), { size: 'lg', caption: 'concluído' })
const clamped = computed(() => Math.max(0, Math.min(100, Math.round(props.value))))
</script>

<template lang="pug">
.gradua-progress-ring(:class="`is-${size}`" role="progressbar" :aria-valuenow="clamped" aria-valuemin="0" aria-valuemax="100" :aria-label="`${clamped}% ${caption}`")
  svg(viewBox="0 0 120 120" aria-hidden="true")
    circle.ring-track(cx="60" cy="60" r="52")
    circle.ring-value(cx="60" cy="60" r="52" pathLength="100" :stroke-dasharray="`${clamped} 100`")
  .ring-label
    span.ring-number {{ clamped }}%
    span.ring-caption(v-if="size === 'lg'") {{ caption }}
</template>

<style>
.gradua-progress-ring {
  @apply relative shrink-0;
  &.is-lg { @apply size-40; }
  &.is-sm { @apply size-14; }
  svg { @apply size-full -rotate-90; }
  .ring-track { @apply fill-none stroke-secondary; stroke-width: 10; }
  .ring-value { @apply fill-none stroke-primary transition-[stroke-dasharray] duration-700 ease-out; stroke-width: 10; stroke-linecap: round; }
  .is-sm & .ring-track, .is-sm & .ring-value { stroke-width: 14; }
  .ring-label { @apply absolute inset-0 flex flex-col items-center justify-center; }
  .ring-number { @apply font-heading text-4xl font-bold tracking-tight; .is-sm & { @apply text-sm; } }
  .ring-caption { @apply text-xs text-muted-foreground; }
}
</style>
