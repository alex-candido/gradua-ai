<script setup lang="ts">
import { Bug, MessageCircle } from '@lucide/vue'
</script>

<template lang="pug">
SiteSectionPage(section="institutional" title="Contato" lead="Encontrou um erro, sentiu falta do seu curso ou tem uma ideia? Queremos saber.")
  section.section-band
    SiteContainer.section-band-stack
      .section-cards.is-two
        article.section-card
          Bug
          h3 Erro nos dados do curso
          p
            | Cadeira faltando, pré-requisito errado ou carga horária diferente? Abra uma issue no
            |
            a.section-link(href="https://github.com/alex-candido/dados-curriculares/issues" target="_blank" rel="noopener") repositório de dados
            | , de preferência com o link do PPC ou do SIGAA.
        article.section-card.is-accent
          MessageCircle
          h3 Sugestões e parcerias
          p O canal de contato direto será publicado junto com o lançamento oficial.
</template>
