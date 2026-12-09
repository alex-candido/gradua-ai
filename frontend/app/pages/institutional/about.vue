<script setup lang="ts">
import { ChevronRight, Compass, GitBranch, Lock, Map, Route, Sparkles } from '@lucide/vue'

const audiences = [
  { title: 'Sou estudante', text: 'Descubra quanto falta, o que dá para cursar agora e monte um plano até a formatura.', to: '/', cta: 'Buscar meu curso' },
  { title: 'Sou coordenação', text: 'Confira se a grade do seu curso está certa e veja onde a estrutura cria gargalos.', to: '/transparency/data', cta: 'Ver de onde vêm os dados' },
  { title: 'Faço pesquisa', text: 'Use um banco aberto de matrizes e pré-requisitos, com a fonte de cada dado.', to: '/transparency/data', cta: 'Ver os dados' },
]
const terms = [
  [{ n: 'Cálculo I', s: 'done' }, { n: 'Programação', s: 'done' }, { n: 'Física I', s: 'done' }],
  [{ n: 'Cálculo II', s: 'done' }, { n: 'Estruturas de Dados', s: 'open' }, { n: 'Física II', s: 'open' }],
  [{ n: 'Cálculo III', s: 'open' }, { n: 'Algoritmos', s: 'blocked' }, { n: 'Circuitos', s: 'blocked' }],
]
</script>

<template lang="pug">
SiteSectionPage(section="institutional" title="Sobre o Gradua Aí" highlight="Gradua Aí" lead="Um planejador de curso para quem faz graduação: quanto falta, o que dá para cursar agora e como chegar à formatura.")
  section.section-band
    SiteContainer.section-split
      .section-block
        p.section-kicker Por que existimos
        h2.section-h2 A grade do seu curso #[em não deveria] ser um quebra-cabeça.
        .section-text
          p Pré-requisitos espalhados em PDFs, cargas horárias que não fecham e a pergunta de todo começo de semestre: "o que eu posso pegar agora?".
          p O Gradua Aí junta os dados oficiais do seu curso e responde isso em minutos. Você marca o que já cursou e recebe um plano, semestre a semestre, até a formatura.
      .about-preview(aria-hidden="true")
        .about-preview-col(v-for="(col, i) in terms" :key="i")
          p.about-preview-term {{ i + 1 }}º semestre
          .about-preview-card(v-for="c in col" :key="c.n" :class="`is-${c.s}`") {{ c.n }}
  section.section-band.is-dark
    SiteContainer.section-band-inner
      h2.section-h2 Diga quem você é, #[em e a gente mostra] como o Gradua Aí ajuda.
      .section-cards.about-audiences
        NuxtLink.section-audience(v-for="a in audiences" :key="a.title" :to="a.to")
          div
            h3 {{ a.title }}
            p {{ a.text }}
          span {{ a.cta }} #[ChevronRight.size-4]
  section.section-band.is-white
    SiteContainer
      .section-block
        p.section-kicker O que ele faz
        h2.section-h2 Tudo o que você precisa para #[em decidir a matrícula].
        .section-cards
          article.section-card
            Compass
            h3 Quanto falta
            p Progresso em horas por grupo, obrigatórias, optativas e atividades, com alertas quando algo não bate.
          article.section-card
            Route
            h3 Plano até a formatura
            p Semestre a semestre, respeitando pré-requisitos, o seu limite de horas e a sua meta de formatura.
          article.section-card
            Map
            h3 Mapa de pré-requisitos
            p O que cada cadeira exige e libera, e o caminho crítico que define o mínimo de semestres.
          article.section-card.is-accent
            Sparkles
            h3 Simulações
            p E se eu trancar? E se eu reprovar em Cálculo II? Compare os cenários antes de decidir.
          article.section-card.is-success
            Lock
            h3 Sem conta
            p Funciona sem cadastro. O que você marca fica no endereço da página e no seu navegador.
          article.section-card
            GitBranch
            h3 Dados abertos
            p Grades e pré-requisitos num repositório público, para qualquer um conferir e corrigir.
  section.section-band
    SiteContainer
      .section-block
        p.section-kicker De onde veio
        h2.section-h2 Nasceu na sala de aula, #[em cresceu] para todos os cursos.
        .section-text
          p O Gradua Aí nasceu do Integra Universidade, que começou como trabalho final de Programação Orientada a Objetos (SMD0017) na Universidade Federal do Ceará. Hoje cobre todos os cursos de graduação da UFC, com as grades do SIGAA e os pré-requisitos dos projetos pedagógicos.
          p O próximo passo são as outras instituições do Ceará.
  section#equipe.section-band.is-white
    SiteContainer
      .section-block
        p.section-kicker Quem faz
        h2.section-h2 A #[em equipe] da primeira versão
        p.section-text Estudantes da UFC que criaram o Integra Universidade, a primeira versão, na disciplina de Programação Orientada a Objetos (SMD0017).
        SiteTeam
</template>

<style>
.gradua-site-section-page {
  .about-preview { @apply card grid grid-cols-3 gap-3 p-4; }
  .about-preview-col { @apply space-y-2; }
  .about-preview-term { @apply text-[11px] font-semibold uppercase tracking-wide text-muted-foreground; }
  .about-preview-card {
    @apply rounded-lg border-2 px-3 py-2.5 text-xs font-medium sm:text-sm;
    &.is-done { @apply border-success/50 bg-success-soft; }
    &.is-open { @apply border-brand/50 bg-white; }
    &.is-blocked { @apply border-line text-muted-foreground; }
  }
  .about-audiences { @apply mt-6; }
}
</style>
