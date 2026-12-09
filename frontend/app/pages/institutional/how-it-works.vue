<script setup lang="ts">
import { Info } from '@lucide/vue'
</script>

<template lang="pug">
SiteSectionPage(section="institutional" title="Como funciona" lead="Três passos, sem login, em poucos minutos.")
  section.section-band
    SiteContainer.section-band-stack
      section.section-block
        ol.section-steps
          li.section-step(data-step="1")
            h3 Encontre seu curso
            p Busque sua instituição, escolha o campus, o curso e a estrutura curricular em que você está (o ano de entrada costuma indicar qual é).
          li.section-step(data-step="2")
            h3 Marque o que já cursou
            p Use o atalho "Em que semestre você está?" para marcar tudo de uma vez e depois ajuste o que ficou para trás. Optativas e horas de atividades também contam.
          li.section-step(data-step="3")
            h3 Receba e ajuste seu plano
            p O Gradua Aí monta os próximos semestres respeitando pré-requisitos. Mude o limite de horas, escolha uma trilha, defina a meta de formatura, simule cenários e salve como PDF.
      section.section-block
        h2.section-h2 Como o plano é montado
        .section-cards.is-two
          article.section-card
            h3 Primeiro o que destrava mais
            p Cadeiras que liberam muitas outras (as do caminho crítico) entram antes, para não atrasar a formatura.
          article.section-card
            h3 Dentro do seu limite
            p Cada semestre respeita o limite de horas que você escolhe, dentro do que a estrutura permite.
      .section-callout
        Info
        p
          | O plano é uma estimativa a partir de dados públicos. Oferta de turmas, vagas e regras específicas do seu curso
          | podem mudar o resultado: confirme com a coordenação antes da matrícula.
</template>
