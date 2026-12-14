<script setup lang="ts">
import { Minus, Plus } from '@lucide/vue'

const props = defineProps<{ min: number, max: number, step: number, unit: string, hint?: string, label: string }>()
const value = defineModel<number>({ required: true })
const change = (delta: number) => { value.value = Math.min(props.max, Math.max(props.min, value.value + delta)) }
</script>

<template lang="pug">
.gradua-number-stepper(role="group" :aria-label="label")
  Button.stepper-button(variant="outline" size="icon" :disabled="value <= min" :aria-label="`Menos ${step} ${unit}`" @click="change(-step)")
    Minus
  .stepper-value
    output.stepper-number(aria-live="polite") {{ value }}
    span.stepper-unit {{ unit }}
    span.stepper-hint(v-if="hint") {{ hint }}
  Button.stepper-button(variant="outline" size="icon" :disabled="value >= max" :aria-label="`Mais ${step} ${unit}`" @click="change(step)")
    Plus
</template>

<style>
.gradua-number-stepper {
  @apply flex items-center justify-center gap-6 py-2;
  .stepper-button { @apply size-10 shrink-0 rounded-full; }
  .stepper-value { @apply flex w-36 flex-col items-center; }
  .stepper-number { @apply font-heading text-6xl leading-none font-bold tracking-tight tabular-nums; }
  .stepper-unit { @apply mt-1 text-xs font-semibold tracking-wide text-muted-foreground uppercase; }
  .stepper-hint { @apply mt-1 text-sm text-muted-foreground; }
}
</style>
