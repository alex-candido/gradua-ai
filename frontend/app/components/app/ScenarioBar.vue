<script setup lang="ts">
import { Check, Pencil, Split, Trash2 } from '@lucide/vue'

// Faixa do modo cenário (E se?, spec C1, seção 5): o nome, as duas formaturas e o que fazer com o cenário.
const props = defineProps<{ name: string, graduation?: string | null, mainGraduation?: string | null, busy?: boolean }>()
const emit = defineEmits<{ rename: [], discard: [], adopt: [] }>()

const difference = computed(() => {
  if (!props.graduation || !props.mainGraduation) return ''
  const n = termIndex(props.graduation) - termIndex(props.mainGraduation)
  if (n === 0) return 'mesma formatura'
  const count = Math.abs(n)
  return `${count} ${count === 1 ? 'semestre' : 'semestres'} a ${n > 0 ? 'mais' : 'menos'}`
})
const tone = computed(() => props.graduation && props.mainGraduation
  ? Math.sign(termIndex(props.graduation) - termIndex(props.mainGraduation)) : 0)
</script>

<template lang="pug">
section.gradua-scenario-bar(aria-label="Você está num cenário")
  .scenario-bar-inner
    .scenario-bar-text
      p.scenario-bar-title
        Split.scenario-bar-icon(aria-hidden="true")
        span E se?
        strong {{ props.name }}
      p.scenario-bar-compare(v-if="props.graduation")
        span Formatura {{ props.graduation }}
        template(v-if="props.mainGraduation")
          span · no plano principal {{ props.mainGraduation }} ·
          span.scenario-bar-diff(:class="{ 'is-later': tone > 0, 'is-sooner': tone < 0 }") {{ difference }}
    .scenario-bar-actions
      Button(size="sm" variant="ghost" :disabled="props.busy" @click="emit('rename')")
        Pencil(data-icon="inline-start")
        | Renomear
      Button(size="sm" variant="ghost" :disabled="props.busy" @click="emit('discard')")
        Trash2(data-icon="inline-start")
        | Descartar
      Button(size="sm" variant="secondary" :disabled="props.busy" @click="emit('adopt')")
        Check(data-icon="inline-start")
        | Adotar como principal
</template>

<style>
.gradua-scenario-bar {
  @apply bg-primary text-primary-foreground;
  .scenario-bar-inner { @apply mx-auto flex max-w-6xl flex-col gap-2 px-4 py-2.5 sm:flex-row sm:items-center sm:justify-between sm:px-6; }
  .scenario-bar-text { @apply min-w-0 space-y-0.5; }
  .scenario-bar-title { @apply flex items-center gap-1.5 text-sm; strong { @apply truncate font-semibold; } }
  .scenario-bar-icon { @apply size-4 shrink-0 opacity-80; }
  .scenario-bar-compare { @apply flex flex-wrap gap-x-1 text-xs text-primary-foreground/80; }
  .scenario-bar-diff { @apply font-semibold text-primary-foreground; &.is-later { @apply text-highlight-soft; } }
  .scenario-bar-actions { @apply flex flex-wrap gap-1; [data-variant='ghost'] { @apply text-primary-foreground hover:bg-white/10 hover:text-primary-foreground; } }
}
</style>
