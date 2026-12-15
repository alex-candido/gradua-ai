<script setup lang="ts">
import { Plus, Search } from '@lucide/vue'

export interface EnrollmentCourse { code: string, name: string, hours: number }

const props = defineProps<{ courses: EnrollmentCourse[], available: EnrollmentCourse[] }>()
const selected = defineModel<string[]>({ required: true })

const adding = ref(false)
const search = useTemplateRef<HTMLElement>('search')
const query = ref('')
const MAX_MATCHES = 6

const shown = computed(() => {
  const codes = new Set(props.courses.map(c => c.code))
  return [...props.courses, ...props.available.filter(c => selected.value.includes(c.code) && !codes.has(c.code))]
})
const matches = computed(() => {
  const q = normalize(query.value)
  const codes = new Set(shown.value.map(c => c.code))
  return props.available
    .filter(c => !codes.has(c.code) && (!q || normalize(`${c.code} ${c.name}`).includes(q)))
    .slice(0, MAX_MATCHES)
})
const hours = computed(() => shown.value.filter(c => selected.value.includes(c.code)).reduce((sum, c) => sum + c.hours, 0))

function normalize(text: string) {
  return text.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase().trim()
}
function toggle(code: string, on: boolean | 'indeterminate') {
  selected.value = on === true ? [...selected.value, code] : selected.value.filter(c => c !== code)
}
async function startAdding() {
  adding.value = true
  await nextTick()
  search.value?.querySelector('input')?.focus()
}
function add(code: string) {
  selected.value = [...selected.value, code]
  query.value = ''
}
</script>

<template lang="pug">
.gradua-enrollment-list
  p.enrollment-count {{ selected.length }} {{ selected.length === 1 ? 'cadeira' : 'cadeiras' }} · {{ hours }} h
  ul.enrollment-items(v-if="shown.length")
    li(v-for="c in shown" :key="c.code")
      label.enrollment-item(:data-checked="selected.includes(c.code) || undefined")
        Checkbox(:model-value="selected.includes(c.code)" @update:model-value="on => toggle(c.code, on)")
        span.enrollment-text
          span.enrollment-name {{ c.name }}
          span.enrollment-meta {{ c.code }} · {{ c.hours }} h
  p.enrollment-empty(v-else) O plano não pôs cadeiras neste semestre. Adicione as que você pegou.

  .enrollment-add
    Button(v-if="!adding" variant="outline" size="sm" @click="startAdding")
      Plus
      | Adicionar cadeira
    template(v-else)
      .enrollment-search(ref="search")
        Search.search-icon(aria-hidden="true")
        Input(v-model="query" placeholder="Busque pelo nome ou código" aria-label="Buscar cadeira")
      ul.enrollment-matches(v-if="matches.length")
        li(v-for="c in matches" :key="c.code")
          button.enrollment-match(type="button" @click="add(c.code)")
            span.enrollment-text
              span.enrollment-name {{ c.name }}
              span.enrollment-meta {{ c.code }} · {{ c.hours }} h
            Plus.match-icon(aria-hidden="true")
      p.enrollment-empty(v-else) Nenhuma cadeira encontrada.
</template>

<style>
.gradua-enrollment-list {
  @apply flex flex-col gap-3;
  .enrollment-count { @apply text-sm text-muted-foreground; }
  .enrollment-items, .enrollment-matches { @apply flex flex-col gap-2; }
  .enrollment-item {
    @apply flex cursor-pointer items-start gap-3 rounded-xl border p-3 transition-colors hover:bg-accent/50;
    &[data-checked] { @apply border-primary/40 bg-primary/5; }
  }
  .enrollment-text { @apply flex min-w-0 flex-col; }
  .enrollment-name { @apply text-sm font-medium leading-snug; }
  .enrollment-meta { @apply text-xs text-muted-foreground; }
  .enrollment-empty { @apply text-sm text-muted-foreground; }
  .enrollment-add { @apply flex flex-col gap-2 pt-1; }
  .enrollment-search { @apply relative; }
  .enrollment-search .search-icon { @apply pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-muted-foreground; }
  .enrollment-search input { @apply pl-9; }
  .enrollment-match {
    @apply flex w-full items-center justify-between gap-3 rounded-xl border border-dashed p-3 text-left transition-colors hover:bg-accent/50;
    .match-icon { @apply size-4 shrink-0 text-muted-foreground; }
  }
}
</style>
