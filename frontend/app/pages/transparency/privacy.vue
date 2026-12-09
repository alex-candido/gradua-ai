<script setup lang="ts">
import { CircleCheck } from '@lucide/vue'
</script>

<template lang="pug">
SiteSectionPage(section="transparency" title="Privacidade" lead="O Gradua Aí foi feito para funcionar sabendo o mínimo possível sobre você." draft)
  section.section-band
    SiteContainer.section-band-stack
      section.section-block
        h2.section-h2 Em resumo
        ul.section-summary
          li
            CircleCheck
            div
              strong Sem cadastro
              span Hoje não há conta, login nem coleta de nome ou e-mail.
          li
            CircleCheck
            div
              strong O que você marca fica com você
              span As cadeiras cursadas e as opções do plano ficam no endereço da página; os planos salvos, no armazenamento local do seu navegador.
          li
            CircleCheck
            div
              strong Sem rastreamento
              span Não usamos ferramentas de publicidade nem cookies de rastreamento.
      section.section-block
        h2.section-h2 O que o servidor recebe
        p.section-text
          | Para calcular o plano, o navegador envia ao servidor as cadeiras marcadas e as opções escolhidas, sem nenhuma
          | identificação pessoal. Como em qualquer site, a hospedagem pode registrar dados técnicos de acesso (endereço IP,
          | navegador, horário) por um período limitado, para segurança e diagnóstico.
      section.section-block
        h2.section-h2 Quando houver contas
        p.section-text Se o Gradua Aí passar a oferecer contas, esta página será atualizada antes, explicando o que muda e pedindo o seu consentimento.
</template>
