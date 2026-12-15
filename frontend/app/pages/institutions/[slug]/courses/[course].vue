<script setup lang="ts">
import { ArrowRight, ChevronDown, Info, RefreshCw, Search, TriangleAlert } from '@lucide/vue'

const {
  institutionSlug, detail, course, status, notFound, failed, refresh, missing, terms, facts, electiveQuery, filteredElectives,
  visibleElectives, moreElectives, electives, activities, tracks, suggestedCount, selectedCode, sheetOpen, selected, requiresLine,
  selectCurriculum, planLink,
} = await useCoursePage()

useSeoMeta({
  title: () => course.value ? `Grade de ${course.value.name} da ${course.value.institutionAcronym}: cadeiras, pré-requisitos e duração · Gradua Aí` : 'Curso não encontrado · Gradua Aí',
  description: () => detail.value && course.value
    ? `${course.value.name} (${course.value.campusName}, ${course.value.institutionAcronym}): ${detail.value.standardSemesters} semestres, ${hours(detail.value.limits.totalMinHours)}, as cadeiras de cada semestre e o mapa de pré-requisitos.`
    : undefined,
})
const tab = ref('terms')
</script>

<template lang="pug">
.gradua-page-course
  SiteContainer(v-if="detail && course")
    .course-layout
      .course-main
        Alert.course-alert(v-if="missing")
          TriangleAlert
          AlertTitle A estrutura {{ missing }} não existe neste curso
          AlertDescription Mostramos a estrutura em vigor, {{ detail.code }}.
        CourseHero(:course="course" :code="detail.code" :facts="facts")
        CoursePlanCard.course-plan-inline(
          v-if="detail.curricula.length > 1" :curricula="detail.curricula" :code="detail.code" :to="planLink" @curriculum="selectCurriculum")

        Tabs.course-tabs(v-model="tab")
          TabsList.course-tabs-list
            TabsTrigger(value="terms") Semestres
            TabsTrigger(value="map") Mapa de pré-requisitos
            TabsTrigger(value="electives") Optativas e atividades
          TabsContent(value="terms")
            p.course-tab-lead As obrigatórias e atividades de cada semestre, na ordem sugerida pelo curso. Toque numa cadeira para ver o que ela exige e o que libera.
            TermTimeline(:terms="terms" label="Semestres do curso")
              template(#term="{ term }")
                TermColumn(:name="term.name" :hours="term.hours" :count="term.count")
                  ComponentChip(
                    v-for="i in term.items" :key="i.code" :name="i.name" status="catalog" :code="i.activity ? '' : i.code" :hours="i.hours"
                    :detail="i.activity && i.kind !== i.name ? i.kind : ''" @click="selectedCode = i.code")
                  button.course-elective-slot(v-if="term.electives" type="button" @click="tab = 'electives'")
                    span.course-elective-slot-title Optativas
                    span.course-elective-slot-text {{ term.electives }} para escolher
          TabsContent(value="map")
            CurriculaPrerequisiteMap(:items="detail.components" :done="[]" catalog)
          TabsContent(value="electives")
            template(v-for="t in tracks" :key="t.slug")
              h3.course-subtitle Trilha: {{ t.name }}
              p.course-tab-lead(v-if="t.description") {{ t.description }}
              .course-chips
                ComponentChip(
                  v-for="i in t.items" :key="i.code" :name="i.name" status="catalog" :code="i.code" :hours="i.hours"
                  @click="selectedCode = i.code")
            .course-electives-head
              h3.course-subtitle Optativas #[span.course-subtitle-count {{ electives.length }}]
              label.course-electives-search
                Search
                input(v-model="electiveQuery" type="search" placeholder="Buscar optativa" aria-label="Buscar optativa")
            p.course-tab-lead É preciso cursar {{ hours(detail.limits.electiveMinHours) }} em optativas, escolhidas entre estas.
            .course-chips(v-if="visibleElectives.length")
              ComponentChip(
                v-for="i in visibleElectives" :key="i.code" :name="i.name" status="catalog" :code="i.code" :hours="i.hours"
                :detail="requiresLine(i)" @click="selectedCode = i.code")
            p.course-empty(v-else) Nenhuma optativa com esse nome.
            Button.course-more(v-if="filteredElectives.length > visibleElectives.length" variant="outline" @click="moreElectives")
              | Ver mais {{ filteredElectives.length - visibleElectives.length }} optativas
              ChevronDown(data-icon="inline-end")
            template(v-if="activities.length")
              h3.course-subtitle Atividades
              .course-chips
                ComponentChip(
                  v-for="i in activities" :key="i.code" :name="i.name" status="catalog" :hours="i.hours" :detail="i.kind !== i.name ? i.kind : ''"
                  @click="selectedCode = i.code")

        section.course-notes
          Alert(v-if="suggestedCount")
            Info
            AlertTitle Pré-requisitos sugeridos
            AlertDescription {{ suggestedCount }} cadeiras têm pré-requisitos sugeridos pelo Gradua Aí, porque o curso não publicou todos. Eles aparecem marcados como “sugerido” e não são oficiais.
          p.course-source
            | Fonte: estrutura {{ detail.code }} da {{ course.institutionAcronym }}, do SIGAA e do projeto pedagógico do curso.
            NuxtLink(to="/transparency/data") Ver as fontes

      .course-side
        CoursePlanCard.course-plan(:curricula="detail.curricula" :code="detail.code" :to="planLink" @curriculum="selectCurriculum")

    .course-mobile-bar
      Button(size="lg" as-child)
        NuxtLink(:to="planLink")
          | Planejar este curso
          ArrowRight(data-icon="inline-end")

    ComponentSheet(
      v-model:open="sheetOpen" :item="selected?.item ?? null" :requires="selected?.requires ?? []"
      :suggested="selected?.suggested ?? []" :unlocks="selected?.unlocks ?? []" @select="selectedCode = $event")

  SiteContainer(v-else-if="notFound")
    .course-state
      p.course-state-code 404
      h1.course-state-title Não encontramos este curso
      p.course-state-text O endereço pode estar errado, ou o curso saiu do catálogo. Veja os cursos que a universidade tem.
      Button(as-child)
        NuxtLink(:to="`/institutions/${institutionSlug}`") Ver os cursos

  SiteContainer(v-else-if="failed")
    .course-state
      h1.course-state-title Não foi possível carregar o curso
      p.course-state-text Pode ser a conexão. Tente de novo em alguns segundos.
      Button(variant="outline" :disabled="status === 'pending'" @click="refresh()")
        RefreshCw(data-icon="inline-start")
        | Tentar de novo

  SiteContainer.course-loading(v-else)
    Skeleton.h-4.w-48
    Skeleton.mt-8.h-12(class="w-2/3")
    .course-loading-grid
      Skeleton.h-24.rounded-2xl(v-for="n in 4" :key="n")
</template>

<style>
.gradua-page-course {
  .course-layout { @apply grid gap-8 py-8 pb-28 md:py-12 lg:grid-cols-[minmax(0,1fr)_300px] lg:gap-10 lg:pb-16; }
  .course-main { @apply flex min-w-0 flex-col gap-10; }
  .course-alert { @apply mb-2; }
  .course-side { @apply hidden lg:block; }
  .course-plan { @apply sticky top-24; }
  .course-plan-inline { @apply lg:hidden; }
  .course-tabs { @apply gap-5; }
  .course-tabs-list { @apply w-full justify-start overflow-x-auto overflow-y-hidden; scrollbar-width: none; }
  .course-tab-lead { @apply mb-4 text-sm text-pretty text-muted-foreground; }
  .course-subtitle { @apply mt-2 mb-2 flex items-center gap-2 font-heading text-lg font-semibold; }
  .course-subtitle-count { @apply rounded-full bg-muted px-2 py-0.5 text-xs font-medium text-muted-foreground tabular-nums; }
  .course-elective-slot { @apply flex w-full flex-col gap-0.5 rounded-xl border border-dashed border-primary/40 px-3 py-2.5 text-left transition hover:bg-card; }
  .course-elective-slot-title { @apply text-sm font-medium; }
  .course-elective-slot-text { @apply text-xs text-muted-foreground; }
  .course-chips { @apply mb-6 grid gap-2 sm:grid-cols-2 xl:grid-cols-3; }
  .course-electives-head { @apply flex flex-wrap items-center justify-between gap-3; }
  .course-electives-search {
    @apply flex h-10 w-full items-center gap-2 rounded-xl border bg-card px-3 sm:w-64;
    &:focus-within { @apply border-ring ring-4 ring-ring/15; }
    svg { @apply size-4 shrink-0 text-muted-foreground; }
    input { @apply h-full min-w-0 flex-1 bg-transparent text-base outline-none sm:text-sm; }
  }
  .course-empty { @apply mb-6 text-sm text-muted-foreground; }
  .course-more { @apply mb-8 w-full; }
  .course-notes { @apply flex flex-col gap-3; }
  .course-source { @apply text-xs text-muted-foreground; a { @apply ml-1 font-medium text-primary hover:underline; } }
  .course-mobile-bar { @apply fixed inset-x-0 bottom-0 z-30 border-t bg-background/90 p-3 backdrop-blur lg:hidden; a { @apply w-full; } }
  .course-state { @apply flex max-w-xl flex-col items-start gap-3 py-20 md:py-28; }
  .course-state-code { @apply font-heading text-sm font-semibold text-highlight; }
  .course-state-title { @apply font-heading text-3xl font-bold tracking-tight text-balance; }
  .course-state-text { @apply mb-2 text-muted-foreground text-pretty; }
  .course-loading { @apply py-10; }
  .course-loading-grid { @apply mt-12 grid grid-cols-2 gap-3 lg:grid-cols-4; }
}
</style>
