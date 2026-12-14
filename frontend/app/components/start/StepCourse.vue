<script setup lang="ts">
import { ArrowRight, Search } from '@lucide/vue'
import type { CourseCard, InstitutionDetail } from '~/types/gradua'

const props = defineProps<{ detail: InstitutionDetail | null, selected: string, loading: boolean }>()
const emit = defineEmits<{ select: [course: CourseCard] }>()
const { query, campus, degree, shift, options, campusCounts, groups, total } = useCourseChoices(toRef(props, 'detail'))
const countOf = (key: string) => campusCounts.value[key] ?? 0
</script>

<template lang="pug">
.gradua-start-step
  .start-grid(v-if="loading")
    Skeleton.h-20.rounded-2xl(v-for="n in 6" :key="n")
  .start-missing(v-else-if="!detail")
    p.start-missing-title Ainda não temos os cursos desta universidade
    p.start-missing-text Estamos trazendo as estruturas curriculares aos poucos. Volte e escolha outra, ou peça a inclusão.
    Button(variant="link" as-child)
      NuxtLink(to="/institutional/contact")
        | Pedir inclusão
        ArrowRight(data-icon="inline-end")
  template(v-else)
    .start-search
      Search
      input(v-model="query" type="search" placeholder="Nome do curso" aria-label="Buscar curso" autofocus)
    .start-filters
      Select(v-if="options.campuses.length > 1" v-model="campus")
        SelectTrigger.start-select(aria-label="Campus")
          SelectValue
        SelectContent
          SelectItem(value="all") Todos os campi
          SelectItem(v-for="o in options.campuses" :key="o.value" :value="o.value" :disabled="!countOf(o.value)") {{ o.label }}
      Select(v-if="options.degrees.length > 1" v-model="degree")
        SelectTrigger.start-select(aria-label="Grau")
          SelectValue
        SelectContent
          SelectItem(value="all") Todos os graus
          SelectItem(v-for="o in options.degrees" :key="o.value" :value="o.value") {{ o.label }}
      Select(v-if="options.shifts.length > 1" v-model="shift")
        SelectTrigger.start-select(aria-label="Turno")
          SelectValue
        SelectContent
          SelectItem(value="all") Todos os turnos
          SelectItem(v-for="o in options.shifts" :key="o.value" :value="o.value") {{ o.label }}
    template(v-for="g in groups" :key="g.name")
      p.start-group(v-if="options.campuses.length > 1") {{ g.name }} #[span {{ g.courses.length }}]
      .start-grid(role="radiogroup" :aria-label="`Cursos em ${g.name}`")
        StartChoiceCard(
          v-for="c in g.courses" :key="c.slug" :title="c.shortName" :selected="c.slug === selected"
          :meta="`${c.degreeLabel} · ${c.shiftLabel} · ${c.standardSemesters} semestres`" @click="emit('select', c)")
    p.start-empty(v-if="!total") Nenhum curso encontrado. Tente outro nome ou tire os filtros.
</template>
