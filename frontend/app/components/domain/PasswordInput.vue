<script setup lang="ts">
import { Eye, EyeOff } from '@lucide/vue'

const props = defineProps<{ id: string, autocomplete: 'current-password' | 'new-password', strength?: boolean, placeholder?: string }>()
const model = defineModel<string>({ default: '' })
const visible = ref(false)
const level = computed(() => passwordStrength(model.value))
</script>

<template lang="pug">
.gradua-password-input
  InputGroup
    InputGroupInput(
      :id="props.id" v-model="model" :type="visible ? 'text' : 'password'" required minlength="8" maxlength="72"
      :autocomplete="props.autocomplete" :placeholder="props.placeholder")
    InputGroupAddon(align="inline-end")
      InputGroupButton(size="icon-xs" :aria-label="visible ? 'Ocultar senha' : 'Mostrar senha'" :aria-pressed="visible" @click="visible = !visible")
        EyeOff(v-if="visible")
        Eye(v-else)
  .password-strength(v-if="props.strength" :data-level="level.score" aria-live="polite")
    .password-strength-bars(aria-hidden="true")
      span.password-strength-bar(v-for="n in 3" :key="n" :class="{ 'is-on': n <= level.score }")
    span.password-strength-label {{ level.label }}
</template>

<style>
.gradua-password-input {
  @apply flex flex-col gap-2;
  .password-strength { @apply flex items-center gap-3 text-xs text-muted-foreground; }
  .password-strength-bars { @apply flex flex-1 gap-1; }
  .password-strength-bar { @apply h-1 flex-1 rounded-full bg-muted transition-colors; }
  .password-strength[data-level="1"] .is-on { @apply bg-destructive; }
  .password-strength[data-level="2"] .is-on { @apply bg-highlight; }
  .password-strength[data-level="3"] .is-on { @apply bg-success; }
  .password-strength-label { @apply w-36 text-right; }
}
</style>
