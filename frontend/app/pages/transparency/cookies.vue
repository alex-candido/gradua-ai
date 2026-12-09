<script setup lang="ts">
import { CircleCheck } from '@lucide/vue'
</script>

<template lang="pug">
SiteSectionPage(section="transparency" title="Cookies" lead="Nenhum cookie de rastreamento ou publicidade." draft)
  section.section-band
    SiteContainer.section-band-stack
      ul.section-summary
        li
          CircleCheck
          div
            strong Planos salvos no navegador
            span Ficam no armazenamento local (localStorage), assim como o aviso de novidades que você fechou. Nada disso é enviado a servidores, e pode ser apagado em "Meus planos" ou limpando os dados do site.
        li
          CircleCheck
          div
            strong Sem cookies de terceiros
            span Não há anúncios, pixels de redes sociais nem ferramentas de análise que rastreiem você.
</template>
