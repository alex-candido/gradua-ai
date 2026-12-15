<script setup lang="ts">
import { Check, ChevronDown, Plus, Split } from '@lucide/vue'
import type { ScenarioSummary } from '~/types/gradua'

// Botão "E se?" do Meu curso: os cenários do curso, o plano principal e "Novo cenário" (spec C1, seção 8).
const props = defineProps<{
  scenarios: ScenarioSummary[], currentId: string, mainId: string, mainGraduation?: string | null, limit?: number, busy?: boolean,
}>()
const emit = defineEmits<{ select: [id: string], create: [] }>()
const full = computed(() => props.scenarios.length >= (props.limit ?? 5))
</script>

<template lang="pug">
DropdownMenu
  DropdownMenuTrigger(as-child)
    Button.gradua-scenario-menu(variant="outline" size="sm" :disabled="props.busy")
      Split(data-icon="inline-start")
      | E se?
      ChevronDown(data-icon="inline-end")
  DropdownMenuContent.scenario-menu-content(align="end")
    DropdownMenuLabel.scenario-menu-label Teste outro caminho sem mexer no seu plano
    DropdownMenuItem(@select="emit('select', props.mainId)")
      Check.scenario-menu-check(:class="{ 'is-on': props.currentId === props.mainId }")
      span.scenario-menu-name Plano principal
      span.scenario-menu-when(v-if="props.mainGraduation") {{ props.mainGraduation }}
    DropdownMenuItem(v-for="s in props.scenarios" :key="s.id" @select="emit('select', s.id)")
      Check.scenario-menu-check(:class="{ 'is-on': props.currentId === s.id }")
      span.scenario-menu-name {{ s.name }}
      span.scenario-menu-when(v-if="s.graduation") {{ s.graduation }}
    DropdownMenuSeparator
    DropdownMenuItem(:disabled="full" @select="emit('create')")
      Plus
      span {{ full ? `Até ${props.limit ?? 5} cenários: descarte um para criar outro` : 'Novo cenário' }}
</template>

<style>
.scenario-menu-content {
  @apply w-72;
  .scenario-menu-label { @apply text-xs font-normal text-muted-foreground; }
  .scenario-menu-check { @apply opacity-0; &.is-on { @apply opacity-100; } }
  .scenario-menu-name { @apply min-w-0 flex-1 truncate; }
  .scenario-menu-when { @apply text-xs text-muted-foreground tabular-nums; }
}
</style>
