<script setup lang="ts">
import type { CatalogVersion } from '~/types/gradua'
import { BadgeCheck, FileText, Info, Lightbulb, Table } from '@lucide/vue'

const { fetchInstitutions } = useInstitutions()
const { data: institutions } = await useAsyncData('transparency:institutions', () => fetchInstitutions())
const { data: catalog } = await useAsyncData('transparency:catalog', () => $fetch<CatalogVersion | null>('/api/v1/public/catalog').catch(() => null))
const importedAt = computed(() => catalog.value ? new Date(catalog.value.importedAt).toLocaleDateString('pt-BR') : '')
const courses = computed(() => (institutions.value ?? []).reduce((sum, i) => sum + i.courseCount, 0))
</script>

<template lang="pug">
SiteSectionPage(section="transparency" title="De onde vêm os dados" lead="Tudo o que o Gradua Aí mostra vem de documentos públicos das instituições, e fica aberto para qualquer pessoa conferir.")
  section.section-band
    SiteContainer.section-band-stack
      section.section-stats(v-if="institutions")
        .section-stat
          strong {{ institutions.length }}
          span {{ institutions.length === 1 ? 'instituição' : 'instituições' }}
        .section-stat
          strong {{ courses }}
          span cursos de graduação
        .section-stat(v-if="catalog")
          strong {{ catalog.version }}
          span versão dos dados, de {{ importedAt }}
        .section-stat
          strong CC BY
          span licença 4.0
      section.section-block
        h2.section-h2 As fontes
        .section-cards.is-two
          article.section-card
            Table
            h3 Matriz curricular (SIGAA)
            p Cadeiras, cargas horárias, semestre sugerido e limites de cada estrutura, dos relatórios públicos do sistema acadêmico.
          article.section-card
            FileText
            h3 Pré-requisitos (PPC)
            p Lidos do Projeto Pedagógico de cada curso: por script e, quando a tabela é difícil, por um modelo de IA aplicado só às páginas da tabela.
      section.section-block
        h2.section-h2 Oficial e sugerido
        .section-cards.is-two
          article.section-card.is-success
            BadgeCheck
            h3 Oficial
            p Veio do SIGAA ou do PPC publicado do curso. É o que bloqueia ou libera cadeiras no seu plano.
          article.section-card.is-accent
            Lightbulb
            h3 Sugerido (não oficial)
            p Quando o curso ainda não tem PPC publicado, mostramos os pré-requisitos que as mesmas cadeiras têm em outros cursos. Aparecem marcados e não bloqueiam o plano.
      section.section-block
        h2.section-h2 Repositório aberto
        p.section-text
          | Os dados ficam no repositório público
          |
          a(href="https://github.com/alex-candido/dados-curriculares" target="_blank" rel="noopener") dados-curriculares
          | , em CSV. Cada estrutura tem um arquivo de fontes dizendo de onde veio cada parte e quando foi coletada. O site
          | importa uma versão fixa desse repositório, então tudo o que você vê aqui pode ser rastreado.
      .section-callout
        Info
        p Os dados podem conter erros ou estar desatualizados. Confirme com a coordenação do seu curso antes de decidir a matrícula.
</template>
