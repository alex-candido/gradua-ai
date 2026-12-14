<script setup lang="ts">
import { ArrowRight, GraduationCap, Search, Sparkles, X } from '@lucide/vue'
import { onClickOutside } from '@vueuse/core'
import type { InstitutionSummary } from '~/types/gradua'

const latestUpdate = updates[0]!
const props = defineProps<{ institutions: InstitutionSummary[] }>()
const { query, open, active, items, institutionItems, courseItems, searching, move, go, clear } = useLandingSearch(toRef(props, 'institutions'))
const box = useTemplateRef<HTMLElement>('box')
const input = useTemplateRef<HTMLInputElement>('input')
onClickOutside(box, () => { open.value = false })

const activeId = computed(() => items.value[active.value]?.id)
const indexOf = (id: string) => items.value.findIndex(i => i.id === id)
function reset() {
  clear()
  input.value?.focus()
}
</script>

<template lang="pug">
section.gradua-landing-hero
  .hero-backdrop(aria-hidden="true")
  SiteContainer.hero-layout
    .hero-copy
      NuxtLink.hero-eyebrow(to="/institutional/updates")
        span.hero-eyebrow-new Novo
        span.hero-eyebrow-text {{ latestUpdate.title }}
        ArrowRight.hero-eyebrow-arrow
      h1.hero-title
        | Saiba quanto falta e
        span.hero-title-accent  o caminho até a formatura.
      p.hero-lead Escolha o curso, marque o que já cursou e veja o plano semestre a semestre até se formar.

      .hero-search(ref="box")
        .hero-search-field
          Search.hero-search-icon
          input#hero-search.hero-search-input(
            ref="input" v-model="query" type="search" role="combobox" autocomplete="off"
            placeholder="Universidade ou curso" aria-label="Buscar universidade ou curso"
            aria-autocomplete="list" aria-controls="hero-search-list" :aria-expanded="open"
            :aria-activedescendant="activeId"
            @focus="open = true" @input="open = true"
            @keydown.down.prevent="move(1)" @keydown.up.prevent="move(-1)"
            @keydown.enter.prevent="go()" @keydown.esc.prevent="open = false")
          Spinner.hero-search-spinner(v-if="searching")
          button.hero-search-clear(v-else-if="query" type="button" aria-label="Limpar a busca" @click="reset") #[X]
          Button.hero-search-button(size="sm" @click="go()") Buscar
        Transition(name="hero-pop")
          #hero-search-list.hero-results(v-if="open" role="listbox" aria-label="Resultados da busca")
            template(v-if="items.length")
              div(v-if="institutionItems.length" role="group" aria-labelledby="hero-group-institutions")
                p#hero-group-institutions.hero-results-label Universidades
                button.hero-result(
                  v-for="item in institutionItems" :id="item.id" :key="item.id" type="button" role="option"
                  :aria-selected="item.id === activeId" :class="{ 'is-active': item.id === activeId }"
                  tabindex="-1" @mouseenter="active = indexOf(item.id)" @click="go(item)")
                  span.hero-result-mark {{ item.mark }}
                  span.hero-result-text
                    span.hero-result-name {{ item.name }}
                    span.hero-result-meta {{ item.meta }}
                  ArrowRight.hero-result-arrow
              div(v-if="courseItems.length" role="group" aria-labelledby="hero-group-courses")
                p#hero-group-courses.hero-results-label Cursos
                button.hero-result(
                  v-for="item in courseItems" :id="item.id" :key="item.id" type="button" role="option"
                  :aria-selected="item.id === activeId" :class="{ 'is-active': item.id === activeId }"
                  tabindex="-1" @mouseenter="active = indexOf(item.id)" @click="go(item)")
                  span.hero-result-mark.is-course #[GraduationCap]
                  span.hero-result-text
                    span.hero-result-name {{ item.name }}
                    span.hero-result-meta {{ item.meta }}
                  ArrowRight.hero-result-arrow
              p.hero-results-hint #[kbd ↑] #[kbd ↓] para escolher · #[kbd Enter] para abrir
            .hero-results-empty(v-else-if="!searching")
              p Nada encontrado para “{{ query }}”.
              NuxtLink.hero-results-request(to="/institutional/contact") Peça a sua universidade #[ArrowRight]

      .hero-actions
        Button(as-child)
          NuxtLink(to="/app/start")
            | Começar meu plano
            Sparkles(data-icon="inline-end")
        Button.hero-secondary(variant="secondary" as-child)
          a(href="#como-funciona")
            | Ver como funciona
            ArrowRight.hero-secondary-arrow(data-icon="inline-end")

    IllustrationHeroPhone.hero-visual
</template>

<style>
.gradua-landing-hero {
  @apply relative -mt-17 overflow-x-clip pt-17;
  .hero-backdrop {
    @apply absolute inset-0 -z-10 overflow-hidden;
    background:
      radial-gradient(60rem 30rem at 85% -10%, color-mix(in oklab, var(--primary) 18%, transparent), transparent 70%),
      radial-gradient(40rem 24rem at -10% 110%, color-mix(in oklab, var(--color-highlight) 14%, transparent), transparent 70%);
    &::after {
      content: '';
      @apply absolute inset-0 opacity-60;
      background-image: linear-gradient(var(--border) 1px, transparent 1px), linear-gradient(90deg, var(--border) 1px, transparent 1px);
      background-size: 48px 48px;
      mask-image: radial-gradient(ellipse at 70% 30%, black, transparent 70%);
    }
  }
  .hero-layout { @apply grid grid-cols-1 items-center gap-12 py-16 md:py-24 lg:grid-cols-[1.15fr_1fr]; }
  .hero-copy { @apply flex min-w-0 flex-col items-start; }
  .hero-eyebrow {
    @apply inline-flex max-w-full items-center gap-2 rounded-full border bg-card/70 py-1 pr-3 pl-1 text-xs font-medium backdrop-blur transition hover:border-primary/40 hover:bg-card;
  }
  .hero-eyebrow-new { @apply shrink-0 rounded-full bg-highlight px-2 py-0.5 font-semibold text-white; }
  .hero-eyebrow-text { @apply truncate; }
  .hero-eyebrow-arrow { @apply size-3.5 shrink-0 text-muted-foreground; }
  .hero-title { @apply mt-5 font-heading text-4xl leading-[1.05] font-bold tracking-tight text-balance text-foreground sm:text-5xl lg:text-6xl; }
  .hero-title-accent { @apply text-primary; }
  .hero-lead { @apply mt-5 max-w-xl text-lg text-pretty text-muted-foreground; }

  .hero-search { @apply relative mt-8 w-full max-w-md; }
  .hero-search-field {
    @apply flex h-12 items-center gap-2 rounded-full border bg-card pr-1.5 pl-4 shadow-sm transition;
    &:focus-within { @apply border-ring ring-4 ring-ring/15; }
  }
  .hero-search-icon { @apply size-4 shrink-0 text-muted-foreground; }
  .hero-search-input {
    @apply h-full min-w-0 flex-1 bg-transparent text-sm outline-none placeholder:text-muted-foreground max-sm:text-base;
    &::-webkit-search-cancel-button { @apply appearance-none; display: none; }
  }
  .hero-search-spinner { @apply size-4 text-muted-foreground; }
  .hero-search-clear { @apply grid size-7 shrink-0 place-items-center rounded-full text-muted-foreground transition hover:bg-muted hover:text-foreground [&_svg]:size-4; }
  .hero-search-button { @apply h-9 shrink-0 rounded-full px-4; }
  .hero-results { @apply absolute inset-x-0 top-full z-30 mt-2 max-h-[min(26rem,60dvh)] overflow-y-auto rounded-2xl border bg-popover p-1.5 shadow-2xl shadow-primary/10; }
  .hero-results-label { @apply px-3 pt-2.5 pb-1 text-xs font-semibold tracking-wide text-muted-foreground uppercase; }
  .hero-result {
    @apply flex w-full items-center gap-3 rounded-xl px-3 py-2 text-left transition;
    &.is-active { @apply bg-accent; .hero-result-arrow { @apply translate-x-0 opacity-100; } }
  }
  .hero-result-mark {
    @apply grid h-9 w-12 shrink-0 place-items-center rounded-lg bg-secondary font-heading text-[0.65rem] font-bold text-primary;
    &.is-course { @apply bg-primary text-primary-foreground [&_svg]:size-4; }
  }
  .hero-result-text { @apply flex min-w-0 flex-1 flex-col; }
  .hero-result-name { @apply truncate text-sm font-medium; }
  .hero-result-meta { @apply truncate text-xs text-muted-foreground; }
  .hero-result-arrow { @apply size-4 shrink-0 -translate-x-1 text-muted-foreground opacity-0 transition; }
  .hero-results-hint {
    @apply mt-1 border-t px-3 pt-2 pb-1 text-xs text-muted-foreground max-sm:hidden;
    kbd { @apply rounded border bg-muted px-1 font-sans text-[0.65rem]; }
  }
  .hero-results-empty { @apply flex flex-col items-start gap-1 px-3 py-4 text-sm text-muted-foreground; }
  .hero-results-request { @apply inline-flex items-center gap-1 font-medium text-primary hover:underline [&_svg]:size-3.5; }
  .hero-pop-enter-active, .hero-pop-leave-active { @apply transition duration-150; }
  .hero-pop-enter-from, .hero-pop-leave-to { @apply -translate-y-1 opacity-0; }

  .hero-actions { @apply mt-5 flex flex-wrap gap-2.5; }
  .hero-secondary-arrow { @apply transition-transform; }
  .hero-secondary:hover .hero-secondary-arrow { @apply translate-x-0.5; }
  .hero-secondary {
    @apply bg-muted text-foreground hover:bg-accent;
    box-shadow: 0 1px 3px rgb(15 76 92 / .08), 0 1px 2px -1px rgb(15 76 92 / .08);
  }
}
</style>
