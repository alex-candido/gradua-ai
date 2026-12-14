<script setup lang="ts">
import { CircleCheck } from '@lucide/vue'
</script>

<template lang="pug">
SiteSectionPage(section="transparency" title="Cookies" lead="Nenhum cookie de rastreamento ou publicidade.")
  section.section-band
    SiteContainer.section-band-stack
      ul.section-summary
        li
          CircleCheck
          div
            strong Cookies de login
            span Quem entra numa conta recebe dois cookies necessários: SESSION (mantém você logado por até 30 dias sem uso) e XSRF-TOKEN (protege os formulários). Somem ao sair da conta ou limpando os dados do site.
        li
          CircleCheck
          div
            strong Rascunho do plano
            span Quem começa um plano sem conta recebe o cookie gradua_draft. Ele liga o rascunho a este navegador, dura 60 dias e não identifica você.
        li
          CircleCheck
          div
            strong Preferências no navegador
            span O aviso de novidades que você fechou fica no armazenamento local (localStorage) e não é enviado a servidores.
        li
          CircleCheck
          div
            strong Sem cookies de terceiros
            span Não há anúncios, pixels de redes sociais nem ferramentas de análise que rastreiem você.
</template>
