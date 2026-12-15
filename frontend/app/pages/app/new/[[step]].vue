<script setup lang="ts">
import { ArrowLeft, ArrowRight, X } from '@lucide/vue'
import { onKeyStroke } from '@vueuse/core'

definePageMeta({ layout: false, key: 'app-start' })
useSeoMeta({ title: 'Criar meu plano · Gradua Aí', robots: 'noindex' })

const {
  draft, current, steps, index, direction, phase, plan, failed, institutions, detail, curriculum, check, institution, course,
  semester, loading, canContinue, trail, go, back, next, syncing, syncError, save, saving, saveError, conflict, selectInstitution, selectCourse, selectCurriculum,
} = useStartWizard()
const question = computed(() => ({
  institution: 'Qual a sua universidade?',
  course: `Qual o seu curso ${institution.value ? `na ${institution.value.acronym}` : ''}?`,
  curriculum: 'Qual a sua estrutura curricular?',
  entry: 'Quando você entrou no curso?',
  completed: `O que você já cursou${course.value ? ` em ${course.value.name}` : ''}?`,
  preferences: 'Como você quer cursar daqui para frente?',
}[current.value]))

const { me } = useAuth()
// O que gerou o plano, para a aluna conferir no resultado.
const choices = computed(() => [
  { step: 'curriculum' as const, group: 'course' as const, label: 'Estrutura', value: draft.value.curriculum },
  { step: 'entry' as const, group: 'course' as const, label: 'Ingresso', value: draft.value.entry ? `${draft.value.entry} · ${semester.value}º semestre` : '' },
  { step: 'completed' as const, group: 'course' as const, label: 'Já feitas', value: `${draft.value.done.length} ${draft.value.done.length === 1 ? 'cadeira' : 'cadeiras'}` },
  { step: 'preferences' as const, group: 'preferences' as const, label: 'Trilha', value: curriculum.value?.tracks.find(t => t.slug === draft.value.track)?.name ?? (curriculum.value?.tracks.length ? 'Ainda não escolhida' : 'O curso não tem trilhas') },
  { step: 'preferences' as const, group: 'preferences' as const, label: 'Carga', value: `até ${draft.value.maxHours} h por semestre` },
  { step: 'preferences' as const, group: 'preferences' as const, label: 'Cadeiras', value: draft.value.maxCourses ? `até ${draft.value.maxCourses} por semestre` : 'sem limite' },
].filter(c => c.value))
const help = computed(() => ({
  institution: 'Procure pela sigla, pelo nome ou pela cidade.',
  course: 'Escolha o curso como aparece no SIGAA.',
  curriculum: 'É a versão do currículo que vale para você. Na dúvida, fique com a que está em vigor.',
  entry: 'O semestre em que você começou o curso.',
  completed: 'Marque as cadeiras em que já passou. O atalho marca semestres inteiros.',
  preferences: 'Dá para mudar tudo isso depois.',
}[current.value]))
const heading = useTemplateRef<HTMLElement>('heading')
watch(current, () => nextTick(() => heading.value?.focus()))
onKeyStroke('Enter', (e) => {
  const target = e.target as HTMLElement
  if (phase.value === 'steps' && target.tagName !== 'BUTTON' && !target.closest('[role="listbox"]')) next()
})
</script>

<template lang="pug">
.gradua-page-start
  header.start-top
    NuxtLink(to="/" aria-label="Gradua Aí, página inicial")
      SiteLogo
    .start-top-right
      Button(variant="ghost" size="icon" as-child)
        NuxtLink(to="/" aria-label="Sair sem terminar")
          X

  main.start-main
    .start-card
      template(v-if="phase === 'steps'")
        .start-head
          StartSteps(:steps="steps" :index="index" :trail="trail" @go="go")
        .start-body
          Transition(:name="`start-${direction}`" mode="out-in")
            section(:key="current")
              h1.start-question(ref="heading" tabindex="-1") {{ question }}
              p.start-help {{ help }}
              Alert.mb-4(v-if="failed" variant="destructive")
                AlertTitle Não deu para montar o plano agora
                AlertDescription Tente de novo em instantes.
              StartStepInstitution(v-if="current === 'institution'" :institutions="institutions" :selected="draft.institution" :loading="loading.institutions" @select="selectInstitution")
              StartStepCourse(v-else-if="current === 'course'" :detail="detail" :selected="draft.course" :loading="loading.courses" @select="selectCourse")
              StartStepCurriculum(v-else-if="current === 'curriculum'" :course="course" :selected="draft.curriculum" @select="selectCurriculum")
              StartStepEntry(v-else-if="current === 'entry'" v-model="draft")
              StartStepCompleted(v-else-if="current === 'completed'" v-model="draft" :curriculum="curriculum" :check="check" :loading="loading.curriculum" :semester="semester")
              StartStepPreferences(v-else v-model="draft" :curriculum="curriculum")
        footer.start-nav
          Button(variant="ghost" :disabled="index === 0" @click="back")
            ArrowLeft(data-icon="inline-start")
            | Voltar
          p.start-nav-info(v-if="current === 'completed' && check") {{ draft.done.length }} {{ draft.done.length === 1 ? 'cadeira' : 'cadeiras' }} · {{ percent(check.progress.total.doneHours, check.progress.total.requiredHours) }}% do curso
          p.start-nav-error(v-if="syncError" role="alert") {{ syncError }}
          Button(:disabled="!canContinue || syncing" @click="next")
            | {{ current === 'preferences' ? 'Gerar meu plano' : 'Continuar' }}
            ArrowRight(data-icon="inline-end")

      StartGenerating(v-else-if="phase === 'generating'")

      template(v-else-if="plan")
        .start-body
          StartResult(:plan="plan" :course-name="course?.name ?? ''" :institution="institution?.acronym ?? ''" :choices="choices" @edit="go")
        footer.start-nav
          Button(variant="ghost" @click="go('completed')")
            ArrowLeft(data-icon="inline-start")
            span Ajustar #[span(class="max-sm:hidden") respostas]
          p.start-nav-error(v-if="saveError" role="alert") {{ saveError }}
          Button.start-nav-save(:disabled="saving" @click="save()")
            | {{ saving ? 'Salvando…' : 'Salvar meu plano' }}
            ArrowRight(data-icon="inline-end")
  Sheet(:open="!!conflict" @update:open="v => { if (!v) conflict = '' }")
    SheetContent.gradua-start-replace(side="bottom")
      SheetHeader
        SheetTitle Você já tem um plano deste curso
        SheetDescription {{ conflict }}
      p.replace-body Substituir encerra o plano atual deste curso e deixa este no lugar. Os ajustes feitos no plano atual não vêm junto.
      SheetFooter.replace-footer
        Button(variant="ghost" @click="conflict = ''") Manter o atual
        Button(:disabled="saving" @click="save(true)") {{ saving ? 'Substituindo…' : 'Substituir' }}
  AuthModal
</template>

<style>
.gradua-start-replace {
  @apply mx-auto max-w-lg rounded-t-3xl;
  .replace-body { @apply px-4 text-sm text-muted-foreground; }
  .replace-footer { @apply flex-row justify-between; }
}
.gradua-page-start {
  .start-top-right { @apply flex items-center gap-2; }
}
.gradua-page-start {
  @apply flex min-h-dvh flex-col bg-background;
  background-image: radial-gradient(50rem 24rem at 50% -10%, color-mix(in oklab, var(--primary) 12%, transparent), transparent 70%);
  .start-top { @apply flex items-center justify-between px-4 py-3 sm:px-6; }
  .start-main { @apply flex flex-1 justify-center md:px-6 md:pb-8; }
  .start-card {
    @apply flex w-full max-w-5xl flex-col;
    @apply md:max-h-[calc(100dvh-6rem)] md:overflow-hidden md:rounded-3xl md:border md:bg-card md:shadow-xl md:shadow-primary/5;
  }
  .start-head { @apply px-4 pt-2 pb-4 md:border-b md:px-8 md:pt-6; }
  .start-body { @apply min-w-0 flex-1 overflow-x-clip px-4 pt-2 pb-28 md:overflow-y-auto md:px-8 md:pt-6 md:pb-6; }
  .start-nav-error { @apply min-w-0 flex-1 truncate text-right text-sm text-destructive; }
  .start-nav {
    @apply fixed inset-x-0 bottom-0 z-30 flex items-center justify-between gap-3 border-t bg-card/95 px-4 py-3 backdrop-blur;
    @apply md:static md:bg-card md:px-8 md:py-4;
  }
  .start-nav-info { @apply text-center text-xs font-medium text-muted-foreground max-sm:hidden sm:text-sm; }
  .start-nav > [data-slot="button"]:last-child:not(.start-nav-save) { @apply max-sm:h-12 max-sm:flex-1 max-sm:text-base; }
  .start-help { @apply -mt-1 mb-5 text-sm text-muted-foreground sm:text-base; }
  .start-question { @apply mb-2 font-heading text-2xl font-bold tracking-tight text-balance outline-none sm:text-3xl; }

  .gradua-start-step { @apply min-w-0 space-y-4; }
  .start-search {
    @apply flex items-center gap-2 rounded-xl border bg-card px-3 [&_svg]:size-4 [&_svg]:text-muted-foreground;
    &:focus-within { @apply border-ring ring-4 ring-ring/15; }
    input { @apply h-11 flex-1 bg-transparent outline-none placeholder:text-muted-foreground; }
    &.is-small input { @apply h-9 text-sm; }
  }
  .start-filters { @apply flex flex-wrap items-center gap-2; }
  .start-pills { @apply flex flex-wrap gap-1.5; }
  .start-pill {
    @apply rounded-full border bg-card px-3 py-1 text-sm transition hover:border-primary/40;
    &.is-on { @apply border-primary bg-primary text-primary-foreground; }
    &:disabled { @apply opacity-40; }
  }
  .start-pill-count { @apply ml-1 text-xs opacity-70; }
  .start-select { @apply h-8 w-auto min-w-36 rounded-full; }
  .start-list-label { @apply pt-1 text-xs font-semibold tracking-wide text-muted-foreground uppercase; }
  .start-list { @apply -mx-1 flex flex-col gap-1; }
  .start-group { @apply flex items-center gap-2 pt-3 text-sm font-semibold; span { @apply rounded-full bg-muted px-2 text-xs text-muted-foreground; } }
  .start-more { @apply w-full; }
  .start-grid { @apply grid gap-3 sm:grid-cols-2 lg:grid-cols-3; }
  .start-term {
    @apply flex flex-col items-center rounded-xl border-2 bg-card py-2 transition sm:w-24 hover:border-primary/40;
    strong { @apply text-sm; }
    span { @apply text-xs text-muted-foreground; }
    &.is-on { @apply border-primary bg-primary text-primary-foreground; span { @apply text-primary-foreground/80; } }
  }
  .start-empty, .start-hint { @apply text-sm text-muted-foreground; }
  .start-missing { @apply flex flex-col items-center gap-2 rounded-2xl border border-dashed p-8 text-center; }
  .start-missing-title { @apply font-heading text-lg font-bold; }
  .start-missing-text { @apply mb-2 max-w-sm text-sm text-muted-foreground; }
  .start-callout { @apply flex max-w-xl items-center gap-3 rounded-2xl bg-highlight-soft p-4 text-sm [&_svg]:size-5 [&_svg]:text-highlight; strong { @apply font-heading text-base; } }
  .start-shortcut { @apply flex flex-wrap items-center gap-3 rounded-2xl bg-secondary p-3 pl-4 text-sm [&>svg]:size-5 [&>svg]:text-primary; p { @apply flex-1; } }
  .start-terms { @apply grid grid-cols-3 gap-2 sm:grid-cols-5 lg:grid-cols-7; }

  .start-forward-enter-active, .start-forward-leave-active, .start-back-enter-active, .start-back-leave-active { @apply transition duration-200 ease-out; }
  .start-forward-enter-from, .start-back-leave-to { @apply translate-x-6 opacity-0; }
  .start-forward-leave-to, .start-back-enter-from { @apply -translate-x-6 opacity-0; }
  .start-fade-enter-active { @apply transition duration-300; }
  .start-fade-enter-from { @apply translate-y-1 opacity-0; }
}
</style>
